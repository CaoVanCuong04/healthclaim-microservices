package com.healthclaim.claim.shared.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.claim.shared.entity.ClaimHistory;

public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Long> {

    List<ClaimHistory> findByClaimIdOrderByChangedAtAsc(Long claimId);
}
