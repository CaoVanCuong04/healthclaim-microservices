package com.healthclaim.claim.shared.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.claim.shared.entity.ClaimReminderLog;

public interface ClaimReminderLogRepository extends JpaRepository<ClaimReminderLog, Long> {

    List<ClaimReminderLog> findByClaimIdOrderBySentAtAsc(Long claimId);
}
