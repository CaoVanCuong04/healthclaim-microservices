package com.healthclaim.claim.shared.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.healthclaim.claim.shared.enums.ClaimStatus;
import com.healthclaim.claim.shared.enums.RejectionCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "claim")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "claim_code", unique = true, length = 20)
    private String claimCode;

    @Column(name = "policy_number", nullable = false, length = 30)
    private String policyNumber;

    @Column(name = "cccd", nullable = false, length = 20)
    private String cccd;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "customer_email", length = 100)
    private String customerEmail;

    @Column(name = "customer_phone", length = 20)
    private String customerPhone;

    @Column(name = "hospitalized_day")
    private LocalDate hospitalizedDay;

    @Column(name = "hospital_discharge_date")
    private LocalDate hospitalDischargeDate;

    @Column(name = "claim_type", nullable = false, length = 20)
    private String claimType;

    @Column(name = "hospital_code", nullable = false, length = 150)
    private String hospitalCode;

    @Column(name = "hospital_name", length = 150)
    private String hospitalName;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Column(name = "submitted_date")
    private LocalDateTime submittedDate;

    @Column(name = "requested_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "approved_amount", precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClaimStatus status;

    @Column(name = "approval_days")
    private Integer approvalDays;

    @Column(name = "bank_code", length = 50)
    private String bankCode;

    @Column(name = "bank_name", length = 50)
    private String bankName;

    @Column(name = "bank_account_number", length = 30)
    private String bankAccountNumber;

    @Column(name = "bank_account_holder", length = 100)
    private String bankAccountHolder;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "reviewed_by", length = 100)
    private String reviewedBy;

    @Column(name = "review_note", columnDefinition = "TEXT")
    private String reviewNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "rejection_code", length = 50)
    private RejectionCode rejectionCode;

    @Column(name = "required_documents", columnDefinition = "TEXT")
    private String requiredDocuments;

    @Builder.Default
    @Column(name = "reminder_count", nullable = false)
    private Integer reminderCount = 0;

    @Column(name = "last_reminder_at")
    private LocalDateTime lastReminderAt;

    @Column(name = "fraud_flag", nullable = false)
    private boolean fraudFlag;

    @Column(name = "fraud_reason", length = 500)
    private String fraudReason;
}
