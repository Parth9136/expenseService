package com.expense.service.dto;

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
public class SplitParticipantDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("bill_id")
    private Long billId;

    @JsonProperty("bill_title")
    private String billTitle;

    @JsonProperty("owner_name")
    private String ownerName;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("friend_name")
    private String friendName;

    @JsonProperty("friend_phone")
    private String friendPhone;

    @JsonProperty("share_amount")
    private BigDecimal shareAmount;

    @JsonProperty("paid_amount")
    private BigDecimal paidAmount;

    @JsonProperty("remaining_amount")
    private BigDecimal remainingAmount;

    @JsonProperty("status")
    private String status;

    @JsonProperty("overdue")
    private Boolean overdue;

    @JsonProperty("days_until_due")
    private Long daysUntilDue;

    @JsonProperty("due_date")
    private String dueDate;

    @JsonProperty("reminder_count")
    private Integer reminderCount;

    @JsonProperty("last_reminder_at")
    private Timestamp lastReminderAt;

    @JsonProperty("paid_at")
    private Timestamp paidAt;
}
