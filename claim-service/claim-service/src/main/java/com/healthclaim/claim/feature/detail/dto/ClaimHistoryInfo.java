package com.healthclaim.claim.feature.detail.dto;

import java.time.LocalDateTime;

public record ClaimHistoryInfo(String fromStatus, String toStatus, String changedBy, LocalDateTime changedAt,
        String reason) {
}
