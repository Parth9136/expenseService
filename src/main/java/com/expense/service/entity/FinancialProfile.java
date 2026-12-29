package com.expense.service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "financial_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "user_id", unique = true, nullable = false)
    private String userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "monthly_income")
    private BigDecimal monthlyIncome;

    @Column(name = "rent_amount")
    private BigDecimal rentAmount;

    @Column(name = "family_support_amount")
    private BigDecimal familySupportAmount;

    @Column(name = "other_fixed_amount")
    private BigDecimal otherFixedAmount;

    @Column(name = "goal_name")
    private String goalName;

    @Column(name = "goal_amount")
    private BigDecimal goalAmount;

    @Column(name = "target_date")
    private String targetDate;

    @Column(name = "target_description")
    private String targetDescription;

    @Column(name = "birthday")
    private String birthday;

    @Column(name = "onboarding_completed")
    private Boolean onboardingCompleted;

    @Column(name = "updated_at")
    private Timestamp updatedAt;

    @PrePersist
    @PreUpdate
    public void touch() {
        this.updatedAt = new Timestamp(System.currentTimeMillis());
        if (this.monthlyIncome == null) this.monthlyIncome = BigDecimal.ZERO;
        if (this.rentAmount == null) this.rentAmount = BigDecimal.ZERO;
        if (this.familySupportAmount == null) this.familySupportAmount = BigDecimal.ZERO;
        if (this.otherFixedAmount == null) this.otherFixedAmount = BigDecimal.ZERO;
        if (this.goalAmount == null) this.goalAmount = BigDecimal.ZERO;
        if (this.onboardingCompleted == null) this.onboardingCompleted = Boolean.FALSE;
    }
}
