package com.healthclaim.claim.feature.review;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthclaim.claim.client.PolicyServiceClient;
import com.healthclaim.claim.feature.review.dto.ClaimApproveRequest;
import com.healthclaim.claim.feature.review.dto.ClaimReviewRequest;
import com.healthclaim.claim.feature.review.dto.ClaimReviewResponse;
import com.healthclaim.claim.shared.entity.Claim;
import com.healthclaim.claim.shared.entity.ClaimHistory;
import com.healthclaim.claim.shared.enums.ClaimStatus;
import com.healthclaim.claim.shared.enums.RejectionCode;
import com.healthclaim.claim.shared.event.ClaimStatusChangedApplicationEvent;
import com.healthclaim.claim.shared.event.ClaimStatusChangedEvent;
import com.healthclaim.claim.shared.exception.ClaimNotFoundException;
import com.healthclaim.claim.shared.exception.InvalidClaimStatusException;
import com.healthclaim.claim.shared.exception.InvalidRequestException;
import com.healthclaim.claim.shared.repository.ClaimHistoryRepository;
import com.healthclaim.claim.shared.repository.ClaimRepository;

@Service
public class ClaimReviewService {

    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final PolicyServiceClient policyServiceClient;
    private final ApplicationEventPublisher applicationEventPublisher;

    public ClaimReviewService(ClaimRepository claimRepository, ClaimHistoryRepository claimHistoryRepository,
            PolicyServiceClient policyServiceClient, ApplicationEventPublisher applicationEventPublisher) {
        this.claimRepository = claimRepository;
        this.claimHistoryRepository = claimHistoryRepository;
        this.policyServiceClient = policyServiceClient;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public ClaimReviewResponse reject(String claimCode, ClaimReviewRequest request) {
        Claim claim = getUnderReviewClaim(claimCode);

        if (request.getReasonDetail() == null || request.getReasonDetail().isBlank()) {
            throw new InvalidRequestException("Vui lòng nhập lý do từ chối");
        }
        if (request.getRejectionCode() == null) {
            throw new InvalidRequestException("Vui lòng chọn mã lý do từ chối");
        }

        return applyRejectStatusChange(claim, request);
    }

    @Transactional
    public ClaimReviewResponse requestMoreInfo(String claimCode, ClaimReviewRequest request) {
        Claim claim = getUnderReviewClaim(claimCode);

        if (request.getRequiredDocuments() == null || request.getRequiredDocuments().isEmpty()) {
            throw new InvalidRequestException("Vui lòng nhập ít nhất một chứng từ cần bổ sung");
        }

        return applyNeedMoreInfoStatusChange(claim, request);
    }

    @Transactional
    public ClaimReviewResponse approve(String claimCode, ClaimApproveRequest request) {
        Claim claim = getUnderReviewClaim(claimCode);

        if (request.getApprovedAmount() == null
                || request.getApprovedAmount().compareTo(BigDecimal.ZERO) <= 0
                || request.getApprovedAmount().compareTo(claim.getRequestedAmount()) > 0) {
            throw new InvalidRequestException("Số tiền duyệt phải lớn hơn 0 và không vượt quá số tiền yêu cầu");
        }

        // Cộng dồn số tiền duyệt vào hạn mức đã dùng của hợp đồng trên Policy Service trước khi cập nhật claim
        policyServiceClient.patchUsedAmount(claim.getPolicyNumber(), request.getApprovedAmount());

        ClaimStatus fromStatus = claim.getStatus();
        LocalDateTime now = LocalDateTime.now();
        String reviewedBy = resolveReviewedBy(request.getReviewedBy());

        claim.setStatus(ClaimStatus.APPROVED);
        claim.setApprovedAmount(request.getApprovedAmount());
        claim.setReviewedBy(reviewedBy);
        claim.setReviewNote(request.getNote());
        claim.setUpdatedAt(now);
        Claim savedClaim = claimRepository.save(claim);

        claimHistoryRepository.save(ClaimHistory.builder()
                .claim(savedClaim)
                .fromStatus(fromStatus.name())
                .toStatus(ClaimStatus.APPROVED.name())
                .changedBy(reviewedBy)
                .reason(request.getNote())
                .changedAt(now)
                .build());

        applicationEventPublisher.publishEvent(new ClaimStatusChangedApplicationEvent(this, ClaimStatusChangedEvent.builder()
                .claimCode(savedClaim.getClaimCode())
                .eventType("APPROVED")
                .customerEmail(savedClaim.getCustomerEmail())
                .customerName(savedClaim.getCustomerName())
                .approvedAmount(savedClaim.getApprovedAmount())
                .bankName(savedClaim.getBankName())
                .bankAccountNumber(savedClaim.getBankAccountNumber())
                .bankAccountHolder(savedClaim.getBankAccountHolder())
                .occurredAt(LocalDateTime.now())
                .build()));

        return ClaimReviewResponse.builder()
                .claimCode(savedClaim.getClaimCode())
                .status(savedClaim.getStatus())
                .approvedAmount(savedClaim.getApprovedAmount())
                .updatedAt(savedClaim.getUpdatedAt())
                .build();
    }

    private Claim getUnderReviewClaim(String claimCode) {
        Claim claim = claimRepository.findByClaimCode(claimCode)
                .orElseThrow(() -> new ClaimNotFoundException("Không tìm thấy hồ sơ bồi thường: " + claimCode));

        if (claim.getStatus() != ClaimStatus.UNDER_REVIEW) {
            throw new InvalidClaimStatusException("Hồ sơ không ở trạng thái chờ duyệt");
        }

        return claim;
    }

    private String resolveReviewedBy(String reviewedBy) {
        return reviewedBy == null || reviewedBy.isBlank() ? "reviewer" : reviewedBy;
    }

    private ClaimReviewResponse applyRejectStatusChange(Claim claim, ClaimReviewRequest request) {
        ClaimStatus fromStatus = claim.getStatus();
        LocalDateTime now = LocalDateTime.now();
        String reviewedBy = resolveReviewedBy(request.getReviewedBy());
        String reason = buildRejectReason(request.getRejectionCode(), request.getReasonDetail());

        claim.setStatus(ClaimStatus.REJECTED);
        claim.setReviewedBy(reviewedBy);
        claim.setReviewNote(request.getReasonDetail());
        claim.setRejectionCode(request.getRejectionCode());
        claim.setRequiredDocuments(null);
        claim.setUpdatedAt(now);
        Claim savedClaim = claimRepository.save(claim);

        claimHistoryRepository.save(ClaimHistory.builder()
                .claim(savedClaim)
                .fromStatus(fromStatus.name())
                .toStatus(ClaimStatus.REJECTED.name())
                .changedBy(reviewedBy)
                .reason(reason)
                .changedAt(now)
                .build());

        applicationEventPublisher.publishEvent(new ClaimStatusChangedApplicationEvent(this, ClaimStatusChangedEvent.builder()
                .claimCode(savedClaim.getClaimCode())
                .eventType("REJECTED")
                .customerEmail(savedClaim.getCustomerEmail())
                .customerName(savedClaim.getCustomerName())
                .rejectionCode(savedClaim.getRejectionCode() != null ? savedClaim.getRejectionCode().name() : null)
                .reasonDetail(savedClaim.getReviewNote())
                .occurredAt(LocalDateTime.now())
                .build()));

        return ClaimReviewResponse.builder()
                .claimCode(savedClaim.getClaimCode())
                .status(savedClaim.getStatus())
                .reasonDetail(request.getReasonDetail())
                .rejectionCode(savedClaim.getRejectionCode())
                .updatedAt(savedClaim.getUpdatedAt())
                .build();
    }

    private ClaimReviewResponse applyNeedMoreInfoStatusChange(Claim claim, ClaimReviewRequest request) {
        ClaimStatus fromStatus = claim.getStatus();
        LocalDateTime now = LocalDateTime.now();
        String reviewedBy = resolveReviewedBy(request.getReviewedBy());
        String reason = buildNeedMoreInfoReason(request.getRequiredDocuments(), request.getAdditionalNote());

        claim.setStatus(ClaimStatus.NEED_MORE_INFO);
        claim.setReviewedBy(reviewedBy);
        claim.setReviewNote(request.getAdditionalNote());
        claim.setRejectionCode(null);
        claim.setRequiredDocuments(joinRequiredDocuments(request.getRequiredDocuments()));
        claim.setUpdatedAt(now);
        Claim savedClaim = claimRepository.save(claim);

        claimHistoryRepository.save(ClaimHistory.builder()
                .claim(savedClaim)
                .fromStatus(fromStatus.name())
                .toStatus(ClaimStatus.NEED_MORE_INFO.name())
                .changedBy(reviewedBy)
                .reason(reason)
                .changedAt(now)
                .build());

        applicationEventPublisher.publishEvent(new ClaimStatusChangedApplicationEvent(this, ClaimStatusChangedEvent.builder()
                .claimCode(savedClaim.getClaimCode())
                .eventType("NEED_MORE_INFO")
                .customerEmail(savedClaim.getCustomerEmail())
                .customerName(savedClaim.getCustomerName())
                .requiredDocuments(request.getRequiredDocuments())
                .additionalNote(request.getAdditionalNote())
                .occurredAt(LocalDateTime.now())
                .build()));

        return ClaimReviewResponse.builder()
                .claimCode(savedClaim.getClaimCode())
                .status(savedClaim.getStatus())
                .additionalNote(request.getAdditionalNote())
                .requiredDocuments(request.getRequiredDocuments())
                .updatedAt(savedClaim.getUpdatedAt())
                .build();
    }

    private String buildRejectReason(RejectionCode rejectionCode, String reasonDetail) {
        return rejectionCode.name() + ": " + reasonDetail;
    }

    private String buildNeedMoreInfoReason(List<String> requiredDocuments, String additionalNote) {
        StringBuilder reason = new StringBuilder("Cần bổ sung: ");
        reason.append(String.join(", ", requiredDocuments));
        if (additionalNote != null && !additionalNote.isBlank()) {
            reason.append(". ").append(additionalNote);
        }
        return reason.toString();
    }

    private String joinRequiredDocuments(List<String> requiredDocuments) {
        if (requiredDocuments == null || requiredDocuments.isEmpty()) {
            return null;
        }
        return String.join("; ", requiredDocuments);
    }
}
