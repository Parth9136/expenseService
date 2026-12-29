package com.expense.service.service;

import com.expense.service.dto.ExpenseDto;
import com.expense.service.entity.Expense;
import com.expense.service.repository.ExpenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private static final Logger log = LoggerFactory.getLogger(ExpenseServiceImpl.class);

    private final ExpenseRepository expenseRepository;
    private final SplitService splitService;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, SplitService splitService) {
        this.expenseRepository = expenseRepository;
        this.splitService = splitService;
    }

    @Override
    public ExpenseDto createExpense(ExpenseDto expenseDto) {
        setDefaults(expenseDto);

        if (expenseDto.getExternalId() != null && expenseRepository.existsByExternalId(expenseDto.getExternalId())) {
            log.info("Duplicate expense skipped external_id={}", expenseDto.getExternalId());
            return expenseDto;
        }

        Expense expense = mapToEntity(expenseDto);
        Expense saved = expenseRepository.save(expense);

        // Incoming money -> try to auto-settle matching pending split dues from friends
        if ("credit".equalsIgnoreCase(saved.getTransactionType()) && saved.getUserId() != null) {
            try {
                int settled = splitService.autoSettleFromCredit(saved.getUserId(), saved.getAmount(), saved.getMerchant());
                if (settled > 0) {
                    log.info("Credit expense {} auto-settled {} split share(s)", saved.getExternalId(), settled);
                }
            } catch (Exception ex) {
                log.warn("Auto-settlement check failed (expense still saved): {}", ex.getMessage());
            }
        }

        return mapToDto(saved);
    }

    @Override
    public ExpenseDto updateExpense(ExpenseDto expenseDto) {
        setDefaults(expenseDto);
        if (expenseDto.getUserId() == null || expenseDto.getExternalId() == null) {
            throw new IllegalArgumentException("user_id and external_id are required for update");
        }

        Optional<Expense> found = expenseRepository.findByUserIdAndExternalId(expenseDto.getUserId(), expenseDto.getExternalId());
        if (found.isEmpty()) {
            throw new IllegalArgumentException("Expense not found for user_id=" + expenseDto.getUserId() + " external_id=" + expenseDto.getExternalId());
        }

        Expense expense = found.get();
        if (expenseDto.getAmount() != null) {
            expense.setAmount(expenseDto.getAmount());
        }
        if (expenseDto.getMerchant() != null && !expenseDto.getMerchant().isBlank()) {
            expense.setMerchant(expenseDto.getMerchant());
        }
        if (expenseDto.getCurrency() != null && !expenseDto.getCurrency().isBlank()) {
            expense.setCurrency(expenseDto.getCurrency());
        }
        if (expenseDto.getCreatedAt() != null) {
            expense.setCreatedAt(expenseDto.getCreatedAt());
        }
        if (expenseDto.getTransactionType() != null) {
            expense.setTransactionType(expenseDto.getTransactionType());
        }
        if (expenseDto.getPlatform() != null) {
            expense.setPlatform(expenseDto.getPlatform());
        }
        if (expenseDto.getCategory() != null) {
            expense.setCategory(expenseDto.getCategory());
        }

        Expense saved = expenseRepository.save(expense);
        return mapToDto(saved);
    }

    @Override
    public List<ExpenseDto> getExpenses(String userId) {
        return expenseRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    @Transactional
    public boolean deleteExpense(String userId, String externalId) {
        Optional<Expense> found = expenseRepository.findByUserIdAndExternalId(userId, externalId);
        if (found.isEmpty()) {
            return false;
        }
        expenseRepository.delete(found.get());
        return true;
    }

    private void setDefaults(ExpenseDto expenseDto) {
        if (Objects.isNull(expenseDto.getCurrency()) || expenseDto.getCurrency().isBlank()) {
            expenseDto.setCurrency("INR");
        }
        if (Objects.isNull(expenseDto.getTransactionType()) || expenseDto.getTransactionType().isBlank()) {
            expenseDto.setTransactionType("debit");
        }
        if (Objects.isNull(expenseDto.getCategory()) || expenseDto.getCategory().isBlank()) {
            expenseDto.setCategory("Other");
        }
        if (Objects.isNull(expenseDto.getPlatform()) || expenseDto.getPlatform().isBlank()) {
            expenseDto.setPlatform("Bank");
        }
    }

    private Expense mapToEntity(ExpenseDto dto) {
        return Expense.builder()
                .externalId(dto.getExternalId())
                .userId(dto.getUserId())
                .amount(dto.getAmount())
                .merchant(dto.getMerchant())
                .currency(dto.getCurrency())
                .transactionType(dto.getTransactionType())
                .platform(dto.getPlatform())
                .category(dto.getCategory())
                .createdAt(dto.getCreatedAt())
                .build();
    }

    private ExpenseDto mapToDto(Expense entity) {
        return ExpenseDto.builder()
                .externalId(entity.getExternalId())
                .userId(entity.getUserId())
                .amount(entity.getAmount())
                .merchant(entity.getMerchant())
                .currency(entity.getCurrency())
                .transactionType(entity.getTransactionType())
                .platform(entity.getPlatform())
                .category(entity.getCategory())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
