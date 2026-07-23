package com.healthclaim.claim.feature.detail.dto;

import java.time.LocalDateTime;

public record ClaimAttachmentInfo(String fileName, String fileUrl, LocalDateTime uploadedAt) {
}
