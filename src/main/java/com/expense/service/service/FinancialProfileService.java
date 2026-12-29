package com.expense.service.service;

import com.expense.service.dto.FinancialProfileDto;

public interface FinancialProfileService {
    FinancialProfileDto getProfile(String userId);

    FinancialProfileDto upsertProfile(FinancialProfileDto dto);
}
