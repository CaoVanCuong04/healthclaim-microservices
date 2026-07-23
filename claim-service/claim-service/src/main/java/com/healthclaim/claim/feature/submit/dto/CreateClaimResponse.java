package com.healthclaim.claim.feature.submit.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.healthclaim.claim.shared.enums.ClaimStatus;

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
public class CreateClaimResponse {

    private String claimCode;
    private ClaimStatus status;
    private LocalDateTime submittedDate;

    private String customerName;
    private String cccd;
    private String policyNumber;

    private String claimType;
    private String hospitalName;
    private BigDecimal requestedAmount;
    private String description;

    private String bankName;
    private String bankAccountNumber;
    private String bankAccountHolder;

    private List<AttachmentInfo> attachments;
}
