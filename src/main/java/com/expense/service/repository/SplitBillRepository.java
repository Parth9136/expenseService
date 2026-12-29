package com.expense.service.repository;

import com.expense.service.entity.SplitBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SplitBillRepository extends JpaRepository<SplitBill, Long> {
    List<SplitBill> findByUserIdOrderByIdDesc(String userId);

    Optional<SplitBill> findByIdAndUserId(Long id, String userId);
}
