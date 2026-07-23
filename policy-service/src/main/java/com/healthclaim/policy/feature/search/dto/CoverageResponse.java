package com.healthclaim.policy.feature.search.dto;

import java.math.BigDecimal;
import java.util.List;

import com.healthclaim.policy.shared.enums.CoverageCode;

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
public class CoverageResponse {

    private Long id;
    private CoverageCode coverageCode;
    private String coverageName;
    private BigDecimal limitAmount;
    private BigDecimal sumInsuredAmount;
    private List<BenefitResponse> benefits;
}
