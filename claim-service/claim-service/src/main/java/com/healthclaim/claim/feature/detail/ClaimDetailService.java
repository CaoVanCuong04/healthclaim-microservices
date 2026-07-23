package com.healthclaim.claim.feature.detail;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.healthclaim.claim.client.PolicyServiceClient;
import com.healthclaim.claim.client.dto.PolicySearchResponse;
import com.healthclaim.claim.feature.detail.dto.ClaimAttachmentInfo;
import com.healthclaim.claim.feature.detail.dto.ClaimDetailResponse;
import com.healthclaim.claim.feature.detail.dto.ClaimHistoryInfo;
import com.healthclaim.claim.feature.detail.dto.ClaimReminderLogInfo;
import com.healthclaim.claim.shared.entity.Claim;
import com.healthclaim.claim.shared.exception.ClaimNotFoundException;
import com.healthclaim.claim.shared.repository.ClaimAttachmentRepository;
import com.healthclaim.claim.shared.repository.ClaimHistoryRepository;
import com.healthclaim.claim.shared.repository.ClaimReminderLogRepository;
import com.healthclaim.claim.shared.repository.ClaimRepository;

@Service
public class ClaimDetailService {

    private static final BigDecimal WARNING_THRESHOLD_RATIO = new BigDecimal("0.8");

    private final ClaimRepository claimRepository;
    private final ClaimAttachmentRepository claimAttachmentRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final ClaimReminderLogRepository claimReminderLogRepository;
    private final PolicyServiceClient policyServiceClient;

    public ClaimDetailService(ClaimRepository claimRepository,
                               ClaimAttachmentRepository claimAttachmentRepository,
                               ClaimHistoryRepository claimHistoryRepository,
                               ClaimReminderLogRepository claimReminderLogRepository,
                               PolicyServiceClient policyServiceClient) {
        this.claimRepository = claimRepository;
        this.claimAttachmentRepository = claimAttachmentRepository;
        this.claimHistoryRepository = claimHistoryRepository;
        this.claimReminderLogRepository = claimReminderLogRepository;
        this.policyServiceClient = policyServiceClient;
    }

    public ClaimDetailResponse getDetail(String claimCode) {
        Claim claim = claimRepository.findByClaimCode(claimCode)
                .orElseThrow(() -> new ClaimNotFoundException("Không tìm thấy hồ sơ bồi thường: " + claimCode));

        PolicySearchResponse policy = null;
        boolean policyDataUnavailable = false;
        try {
            policy = policyServiceClient.searchPolicy(claim.getCccd(), claim.getIncidentDate());
            if (policy == null) {
                policyDataUnavailable = true;
            }
        } catch (Exception e) {
            policyDataUnavailable = true;
        }

        String productName = policyDataUnavailable ? null : policy.getProductName();
        BigDecimal remainingLimit = policyDataUnavailable ? null : policy.getRemainingLimit();
        BigDecimal coverageLimit = policyDataUnavailable ? null : policy.getCoverageLimit();

        String warningMessage = buildWarningMessage(claim.getRequestedAmount(), remainingLimit);

        List<ClaimAttachmentInfo> attachments = claimAttachmentRepository
                .findByClaimIdOrderByUploadedAtAsc(claim.getId()).stream()
                .map(a -> new ClaimAttachmentInfo(a.getFileName(), a.getFileUrl(), a.getUploadedAt()))
                .toList();

        List<ClaimHistoryInfo> history = claimHistoryRepository
                .findByClaimIdOrderByChangedAtAsc(claim.getId()).stream()
                .map(h -> new ClaimHistoryInfo(h.getFromStatus(), h.getToStatus(), h.getChangedBy(), h.getChangedAt(),
                        h.getReason()))
                .toList();

        List<ClaimReminderLogInfo> reminderHistory = claimReminderLogRepository
                .findByClaimIdOrderBySentAtAsc(claim.getId()).stream()
                .map(r -> new ClaimReminderLogInfo(r.getReminderNumber(), r.getRequiredDocumentsSnapshot(), r.getSentAt()))
                .toList();

        return ClaimDetailResponse.builder()
                .claimCode(claim.getClaimCode())
                .status(claim.getStatus())
                .customerName(claim.getCustomerName())
                .cccd(claim.getCccd())
                .policyNumber(claim.getPolicyNumber())
                .productName(productName)
                .claimType(claim.getClaimType())
                .hospitalName(claim.getHospitalName())
                .incidentDate(claim.getIncidentDate())
                .submittedDate(claim.getSubmittedDate())
                .requestedAmount(claim.getRequestedAmount())
                .approvedAmount(claim.getApprovedAmount())
                .description(claim.getDescription())
                .remainingLimitBeforeClaim(remainingLimit)
                .coverageLimit(coverageLimit)
                .warningMessage(warningMessage)
                .policyDataUnavailable(policyDataUnavailable)
                .bankName(claim.getBankName())
                .bankAccountNumber(claim.getBankAccountNumber())
                .bankAccountHolder(claim.getBankAccountHolder())
                .reasonDetail(claim.getReviewNote())
                .additionalNote(claim.getReviewNote())
                .rejectionCode(claim.getRejectionCode())
                .requiredDocuments(parseRequiredDocuments(claim.getRequiredDocuments()))
                .fraudFlag(claim.isFraudFlag())
                .fraudReason(claim.getFraudReason())
                .attachments(attachments)
                .history(history)
                .reminderHistory(reminderHistory)
                .build();
    }

    private List<String> parseRequiredDocuments(String requiredDocuments) {
        if (requiredDocuments == null || requiredDocuments.isBlank()) {
            return null;
        }
        return Arrays.stream(requiredDocuments.split(";"))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private String buildWarningMessage(BigDecimal requestedAmount, BigDecimal remainingLimit) {
        if (remainingLimit == null) {
            return null;
        }
        if (requestedAmount.compareTo(remainingLimit) > 0) {
            return "Số tiền yêu cầu vượt hạn mức còn lại trong năm của khách hàng. Cần kiểm tra kỹ trước khi duyệt.";
        }
        if (requestedAmount.compareTo(remainingLimit.multiply(WARNING_THRESHOLD_RATIO)) >= 0) {
            return "Số tiền yêu cầu gần chạm hạn mức còn lại trong năm của khách hàng. Cần kiểm tra kỹ trước khi duyệt.";
        }
        return null;
    }
}
