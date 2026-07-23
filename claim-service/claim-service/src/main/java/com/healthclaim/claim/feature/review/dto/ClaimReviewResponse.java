package com.healthclaim.claim.feature.review.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.healthclaim.claim.shared.enums.ClaimStatus;
import com.healthclaim.claim.shared.enums.RejectionCode;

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
public class ClaimReviewResponse {

    private String claimCode;
    private ClaimStatus status;
    private BigDecimal approvedAmount;
    private String reasonDetail;
    private String additionalNote;
    private RejectionCode rejectionCode;
    private List<String> requiredDocuments;
    private LocalDateTime updatedAt;
}
