package com.expense.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancialProfileDto {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("monthly_income")
    private BigDecimal monthlyIncome;

    @JsonProperty("rent_amount")
    private BigDecimal rentAmount;

    @JsonProperty("family_support_amount")
    private BigDecimal familySupportAmount;

    @JsonProperty("other_fixed_amount")
    private BigDecimal otherFixedAmount;

    @JsonProperty("goal_name")
    private String goalName;

    @JsonProperty("goal_amount")
    private BigDecimal goalAmount;

    @JsonProperty("target_date")
    private String targetDate;

    @JsonProperty("target_description")
    private String targetDescription;

    @JsonProperty("birthday")
    private String birthday;

    @JsonProperty("onboarding_completed")
    private Boolean onboardingCompleted;

    @JsonProperty("updated_at")
    private Timestamp updatedAt;
}
