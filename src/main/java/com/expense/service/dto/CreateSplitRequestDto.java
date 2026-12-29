package com.expense.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateSplitRequestDto {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("owner_name")
    private String ownerName;

    @NotNull
    @JsonProperty("title")
    private String title;

    @NotNull
    @JsonProperty("total_amount")
    private BigDecimal totalAmount;

    @JsonProperty("bill_date")
    private String billDate;

    @JsonProperty("due_days")
    private Integer dueDays;

    @JsonProperty("split_with_self")
    private Boolean splitWithSelf;

    @NotEmpty
    @JsonProperty("participants")
    private List<ParticipantInputDto> participants;
}
