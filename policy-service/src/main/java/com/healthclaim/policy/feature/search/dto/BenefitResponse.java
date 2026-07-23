package com.healthclaim.policy.feature.search.dto;

import java.math.BigDecimal;

import com.healthclaim.policy.shared.enums.LimitType;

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
public class BenefitResponse {

    private Long id;
    private String benefitCode;
    private String benefitName;
    private BigDecimal limitAmount;
    private LimitType limitType;
    private BigDecimal usedAmount;
    private Boolean waitingPeriodFlag;
    private Integer waitingPeriodDays;
    private Boolean deductibleApplicableFlag;
    private BigDecimal deductibleAmount;
}
