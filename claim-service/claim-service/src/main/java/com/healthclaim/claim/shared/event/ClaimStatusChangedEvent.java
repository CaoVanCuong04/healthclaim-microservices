package com.healthclaim.claim.shared.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
public class ClaimStatusChangedEvent {

    private String claimCode;
    private String eventType;
    private String customerEmail;
    private String customerName;
    private BigDecimal approvedAmount;
    private String rejectionCode;
    private String reasonDetail;
    private List<String> requiredDocuments;
    private String additionalNote;
    private String bankName;
    private String bankAccountNumber;
    private String bankAccountHolder;
    private LocalDateTime occurredAt;
}
