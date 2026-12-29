package com.expense.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SplitBillDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("owner_name")
    private String ownerName;

    @JsonProperty("title")
    private String title;

    @JsonProperty("total_amount")
    private BigDecimal totalAmount;

    @JsonProperty("bill_date")
    private String billDate;

    @JsonProperty("due_days")
    private Integer dueDays;

    @JsonProperty("created_at")
    private Timestamp createdAt;

    @JsonProperty("participants")
    private List<SplitParticipantDto> participants;
}
