package com.healthclaim.claim.feature.reminder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.healthclaim.claim.shared.entity.Claim;
import com.healthclaim.claim.shared.entity.ClaimHistory;
import com.healthclaim.claim.shared.entity.ClaimReminderLog;
import com.healthclaim.claim.shared.enums.ClaimStatus;
import com.healthclaim.claim.shared.event.ClaimStatusChangedApplicationEvent;
import com.healthclaim.claim.shared.event.ClaimStatusChangedEvent;
import com.healthclaim.claim.shared.repository.ClaimHistoryRepository;
import com.healthclaim.claim.shared.repository.ClaimReminderLogRepository;
import com.healthclaim.claim.shared.repository.ClaimRepository;

@Component
public class SupplementReminderJob {

    private static final int REMINDER_THRESHOLD_DAYS = 5;
    private static final int MAX_REMINDER_COUNT = 3;
    private static final String CHANGED_BY_SYSTEM = "system-reminder-job";
    private static final String CHANNEL_EMAIL = "EMAIL";

    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final ClaimReminderLogRepository claimReminderLogRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public SupplementReminderJob(ClaimRepository claimRepository, ClaimHistoryRepository claimHistoryRepository,
            ClaimReminderLogRepository claimReminderLogRepository,
            ApplicationEventPublisher applicationEventPublisher) {
        this.claimRepository = claimRepository;
        this.claimHistoryRepository = claimHistoryRepository;
        this.claimReminderLogRepository = claimReminderLogRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void remindNeedMoreInfoClaims() {
        LocalDateTime now = LocalDateTime.now();
        List<Claim> claims = claimRepository.findByStatus(ClaimStatus.NEED_MORE_INFO);

        for (Claim claim : claims) {
            if (isDueForReminder(claim, now)) {
                sendReminder(claim, now);
            }
        }
    }

    private boolean isDueForReminder(Claim claim, LocalDateTime now) {
        int reminderCount = claim.getReminderCount() == null ? 0 : claim.getReminderCount();
        if (reminderCount >= MAX_REMINDER_COUNT) {
            return false;
        }

        LocalDateTime referenceTime = claim.getLastReminderAt() != null ? claim.getLastReminderAt()
                : claim.getUpdatedAt();
        if (referenceTime == null) {
            return false;
        }

        return referenceTime.isBefore(now.minusDays(REMINDER_THRESHOLD_DAYS));
    }

    private void sendReminder(Claim claim, LocalDateTime now) {
        int newReminderCount = (claim.getReminderCount() == null ? 0 : claim.getReminderCount()) + 1;

        claim.setReminderCount(newReminderCount);
        claim.setLastReminderAt(now);
        Claim savedClaim = claimRepository.save(claim);

        claimHistoryRepository.save(ClaimHistory.builder()
                .claim(savedClaim)
                .fromStatus(ClaimStatus.NEED_MORE_INFO.name())
                .toStatus(ClaimStatus.NEED_MORE_INFO.name())
                .changedBy(CHANGED_BY_SYSTEM)
                .reason("Nhắc bổ sung chứng từ lần " + newReminderCount)
                .changedAt(now)
                .build());

        claimReminderLogRepository.save(ClaimReminderLog.builder()
                .claim(savedClaim)
                .reminderNumber(newReminderCount)
                .requiredDocumentsSnapshot(savedClaim.getRequiredDocuments())
                .channel(CHANNEL_EMAIL)
                .sentAt(now)
                .build());

        applicationEventPublisher.publishEvent(new ClaimStatusChangedApplicationEvent(this,
                ClaimStatusChangedEvent.builder()
                        .claimCode(savedClaim.getClaimCode())
                        .eventType("REMINDER_NEED_MORE_INFO")
                        .customerEmail(savedClaim.getCustomerEmail())
                        .customerName(savedClaim.getCustomerName())
                        .requiredDocuments(splitRequiredDocuments(savedClaim.getRequiredDocuments()))
                        .additionalNote(savedClaim.getReviewNote())
                        .occurredAt(now)
                        .build()));
    }

    private List<String> splitRequiredDocuments(String requiredDocuments) {
        if (requiredDocuments == null || requiredDocuments.isBlank()) {
            return null;
        }
        return Arrays.asList(requiredDocuments.split("; "));
    }
}
