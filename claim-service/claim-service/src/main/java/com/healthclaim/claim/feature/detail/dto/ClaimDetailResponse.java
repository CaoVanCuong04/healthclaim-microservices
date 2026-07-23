package com.healthclaim.claim.feature.detail.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class ClaimDetailResponse {

    private String claimCode;
    private ClaimStatus status;

    private String customerName;
    private String cccd;
    private String policyNumber;
    private String productName;

    private String claimType;
    private String hospitalName;
    private LocalDate incidentDate;
    private LocalDateTime submittedDate;
    private BigDecimal requestedAmount;
    private BigDecimal approvedAmount;
    private String description;

    private BigDecimal remainingLimitBeforeClaim;
    private BigDecimal coverageLimit;
    private String warningMessage;
    private boolean policyDataUnavailable;

    private String bankName;
    private String bankAccountNumber;
    private String bankAccountHolder;
    private String reasonDetail;
    private String additionalNote;
    private RejectionCode rejectionCode;
    private List<String> requiredDocuments;

    private boolean fraudFlag;
    private String fraudReason;

    private List<ClaimAttachmentInfo> attachments;
    private List<ClaimHistoryInfo> history;
    private List<ClaimReminderLogInfo> reminderHistory;
}
