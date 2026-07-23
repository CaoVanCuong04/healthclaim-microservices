package com.healthclaim.claim.shared.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.claim.shared.entity.Claim;
import com.healthclaim.claim.shared.enums.ClaimStatus;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClaimCode(String claimCode);

    List<Claim> findByStatus(ClaimStatus status);

    long countByCccdAndSubmittedDateAfter(String cccd, LocalDateTime submittedDateAfter);
}
