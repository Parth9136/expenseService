package com.expense.service.service;

import com.expense.service.dto.FinancialProfileDto;
import com.expense.service.entity.FinancialProfile;
import com.expense.service.repository.FinancialProfileRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class FinancialProfileServiceImpl implements FinancialProfileService {

    private final FinancialProfileRepository profileRepository;

    public FinancialProfileServiceImpl(FinancialProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    public FinancialProfileDto getProfile(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("user_id is required");
        }
        Optional<FinancialProfile> found = profileRepository.findByUserId(userId);
        return found.map(this::mapToDto).orElse(null);
    }

    @Override
    public FinancialProfileDto upsertProfile(FinancialProfileDto dto) {
        if (dto.getUserId() == null || dto.getUserId().isBlank()) {
            throw new IllegalArgumentException("user_id is required");
        }
        FinancialProfile entity = profileRepository.findByUserId(dto.getUserId())
                .orElseGet(() -> FinancialProfile.builder().userId(dto.getUserId()).build());

        if (dto.getUserName() != null) entity.setUserName(dto.getUserName());
        if (dto.getMonthlyIncome() != null) entity.setMonthlyIncome(dto.getMonthlyIncome());
        if (dto.getRentAmount() != null) entity.setRentAmount(dto.getRentAmount());
        if (dto.getFamilySupportAmount() != null) entity.setFamilySupportAmount(dto.getFamilySupportAmount());
        if (dto.getOtherFixedAmount() != null) entity.setOtherFixedAmount(dto.getOtherFixedAmount());
        if (dto.getGoalName() != null) entity.setGoalName(dto.getGoalName());
        if (dto.getGoalAmount() != null) entity.setGoalAmount(dto.getGoalAmount());
        if (dto.getTargetDate() != null) entity.setTargetDate(dto.getTargetDate());
        if (dto.getTargetDescription() != null) entity.setTargetDescription(dto.getTargetDescription());
        if (dto.getBirthday() != null) entity.setBirthday(dto.getBirthday());
        if (dto.getOnboardingCompleted() != null) entity.setOnboardingCompleted(dto.getOnboardingCompleted());
        if (entity.getMonthlyIncome() == null) entity.setMonthlyIncome(BigDecimal.ZERO);

        FinancialProfile saved = profileRepository.save(entity);
        return mapToDto(saved);
    }

    private FinancialProfileDto mapToDto(FinancialProfile e) {
        return FinancialProfileDto.builder()
                .userId(e.getUserId())
                .userName(e.getUserName())
                .monthlyIncome(e.getMonthlyIncome())
                .rentAmount(e.getRentAmount())
                .familySupportAmount(e.getFamilySupportAmount())
                .otherFixedAmount(e.getOtherFixedAmount())
                .goalName(e.getGoalName())
                .goalAmount(e.getGoalAmount())
                .targetDate(e.getTargetDate())
                .targetDescription(e.getTargetDescription())
                .birthday(e.getBirthday())
                .onboardingCompleted(e.getOnboardingCompleted())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
