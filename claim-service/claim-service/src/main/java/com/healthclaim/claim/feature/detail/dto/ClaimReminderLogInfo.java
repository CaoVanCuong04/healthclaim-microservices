package com.healthclaim.claim.feature.detail.dto;

import java.time.LocalDateTime;

public record ClaimReminderLogInfo(Integer reminderNumber, String requiredDocumentsSnapshot, LocalDateTime sentAt) {
}
