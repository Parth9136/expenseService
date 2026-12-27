package com.expense.service.repository;

import com.expense.service.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserId(String userId);

    Optional<Expense> findByUserIdAndExternalId(String userId, String externalId);

    boolean existsByExternalId(String externalId);
}
