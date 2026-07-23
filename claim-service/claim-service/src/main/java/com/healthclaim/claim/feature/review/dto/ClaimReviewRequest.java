package com.healthclaim.claim.feature.review.dto;

import java.util.List;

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
public class ClaimReviewRequest {

    private String reasonDetail;

    private RejectionCode rejectionCode;

    private List<String> requiredDocuments;

    private String additionalNote;

    private String reviewedBy;
}
