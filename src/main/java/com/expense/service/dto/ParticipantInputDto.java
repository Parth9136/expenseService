package com.expense.service.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParticipantInputDto {

    @JsonProperty("friend_name")
    @JsonAlias({"name", "friendName"})
    private String friendName;

    @JsonProperty("friend_phone")
    @JsonAlias({"phone", "phoneNumber", "friendPhone"})
    private String friendPhone;

    @JsonProperty("share_amount")
    @JsonAlias({"shareAmount", "amount"})
    private BigDecimal shareAmount;
}
