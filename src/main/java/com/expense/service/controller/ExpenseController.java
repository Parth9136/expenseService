package com.expense.service.controller;

import com.expense.service.dto.ExpenseDto;
import com.expense.service.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expense/v1")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping("/getExpense")
    public ResponseEntity<List<ExpenseDto>> getExpense(@RequestParam(value = "user_id") String userId) {
        try {
            return new ResponseEntity<>(expenseService.getExpenses(userId), HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/addExpense")
    public ResponseEntity<ExpenseDto> addExpense(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                                 @Valid @RequestBody ExpenseDto expenseDto) {
        try {
            if ((expenseDto.getUserId() == null || expenseDto.getUserId().isBlank()) && userId != null) {
                expenseDto.setUserId(userId);
            }
            ExpenseDto saved = expenseService.createExpense(expenseDto);
            return new ResponseEntity<>(saved, HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/updateExpense")
    public ResponseEntity<ExpenseDto> updateExpense(@RequestBody ExpenseDto expenseDto) {
        try {
            ExpenseDto updated = expenseService.updateExpense(expenseDto);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IllegalArgumentException ex) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception ex) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/deleteExpense")
    public ResponseEntity<?> deleteExpense(@RequestParam("user_id") String userId,
                                           @RequestParam("external_id") String externalId) {
        boolean deleted = expenseService.deleteExpense(userId, externalId);
        if (deleted) {
            return ResponseEntity.ok(Map.of("deleted", true));
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
