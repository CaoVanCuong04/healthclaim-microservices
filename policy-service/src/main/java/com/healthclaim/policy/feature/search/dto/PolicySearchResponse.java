package com.healthclaim.policy.feature.search.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.healthclaim.policy.shared.enums.PolicyStatus;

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
public class PolicySearchResponse {

    private Long id;
    private String policyNumber;
    private String cccd;
    private String customerName;
    private String productCode;
    private String productName;
    private BigDecimal coverageLimit;
    private BigDecimal usedAmount;
    private BigDecimal remainingLimit;
    private LocalDate startDate;
    private LocalDate endDate;
    private PolicyStatus status;
    private LocalDateTime createdAt;

    @JsonProperty("isValidAtIncidentDate")
    private boolean validAtIncidentDate;

    private InsuredCustomerResponse insuredCustomer;
    private List<CoverageResponse> coverages;
}
