package com.healthclaim.claim.client.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicyUsedAmountResponse {

    private String policyNumber;
    private BigDecimal coverageLimit;
    private BigDecimal usedAmount;
    private BigDecimal remainingLimit;
}
