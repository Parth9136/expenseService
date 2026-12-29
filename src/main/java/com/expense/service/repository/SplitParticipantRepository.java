package com.expense.service.repository;

import com.expense.service.entity.SplitParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SplitParticipantRepository extends JpaRepository<SplitParticipant, Long> {
    List<SplitParticipant> findByUserIdOrderByIdDesc(String userId);

    List<SplitParticipant> findByBillId(Long billId);

    void deleteByBillId(Long billId);

    Optional<SplitParticipant> findByIdAndUserId(Long id, String userId);
}
