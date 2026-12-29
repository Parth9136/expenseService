package com.expense.service.service;

import com.expense.service.dto.ExpenseDto;

import java.util.List;

public interface ExpenseService {

    ExpenseDto createExpense(ExpenseDto expenseDto);

    ExpenseDto updateExpense(ExpenseDto expenseDto);

    List<ExpenseDto> getExpenses(String userId);

    boolean deleteExpense(String userId, String externalId);
}
