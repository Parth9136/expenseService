package com.expense.service.service;

import com.expense.service.dto.ExpenseDto;
import com.expense.service.entity.Expense;
import com.expense.service.repository.ExpenseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private static final Logger log = LoggerFactory.getLogger(ExpenseServiceImpl.class);

    private final ExpenseRepository expenseRepository;
    private final ObjectMapper objectMapper;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, ObjectMapper objectMapper) {
        this.expenseRepository = expenseRepository;
        this.objectMapper = objectMapper;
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

    private void setDefaults(ExpenseDto expenseDto) {
        if (Objects.isNull(expenseDto.getCurrency()) || expenseDto.getCurrency().isBlank()) {
            expenseDto.setCurrency("INR");
        }
    }

    private Expense mapToEntity(ExpenseDto dto) {
        return Expense.builder()
                .externalId(dto.getExternalId())
                .userId(dto.getUserId())
                .amount(dto.getAmount())
                .merchant(dto.getMerchant())
                .currency(dto.getCurrency())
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
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
