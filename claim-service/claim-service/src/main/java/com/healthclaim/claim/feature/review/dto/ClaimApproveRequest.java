package com.healthclaim.claim.feature.review.dto;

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
public class ClaimApproveRequest {

    private BigDecimal approvedAmount;

    private String reviewedBy;

    private String note;
}
