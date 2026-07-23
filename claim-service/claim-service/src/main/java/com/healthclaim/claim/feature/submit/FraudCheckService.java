package com.healthclaim.claim.feature.submit;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

import com.healthclaim.claim.shared.repository.ClaimRepository;

@Service
public class FraudCheckService {

    private static final int MAX_CLAIMS_IN_WINDOW = 3;
    private static final int WINDOW_DAYS = 30;
    private static final int EARLY_CLAIM_DAYS = 30;

    private final ClaimRepository claimRepository;

    public FraudCheckService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    public FraudCheckResult check(String cccd, LocalDate policyStartDate, LocalDate incidentDate) {
        StringBuilder reason = new StringBuilder();

        long recentClaimCount = claimRepository.countByCccdAndSubmittedDateAfter(cccd,
                LocalDateTime.now().minusDays(WINDOW_DAYS));
        if (recentClaimCount >= MAX_CLAIMS_IN_WINDOW) {
            reason.append("Khách hàng đã nộp ").append(recentClaimCount)
                    .append(" hồ sơ trong ").append(WINDOW_DAYS).append(" ngày gần đây");
        }

        if (policyStartDate != null && incidentDate != null) {
            long daysBetween = ChronoUnit.DAYS.between(policyStartDate, incidentDate);
            if (daysBetween <= EARLY_CLAIM_DAYS) {
                if (reason.length() > 0) {
                    reason.append("; ");
                }
                reason.append("Sự cố xảy ra chỉ sau ").append(daysBetween)
                        .append(" ngày kể từ ngày hợp đồng có hiệu lực");
            }
        }

        return new FraudCheckResult(reason.length() > 0, reason.length() > 0 ? reason.toString() : null);
    }

    public record FraudCheckResult(boolean flagged, String reason) {}
}
