package com.expense.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SplitSummaryDto {

    @JsonProperty("total_lent")
    private BigDecimal totalLent;

    @JsonProperty("total_to_receive")
    private BigDecimal totalToReceive;

    @JsonProperty("total_received")
    private BigDecimal totalReceived;

    @JsonProperty("pending_count")
    private Long pendingCount;

    @JsonProperty("overdue_count")
    private Long overdueCount;

    @JsonProperty("due_now_count")
    private Long dueNowCount;
}
