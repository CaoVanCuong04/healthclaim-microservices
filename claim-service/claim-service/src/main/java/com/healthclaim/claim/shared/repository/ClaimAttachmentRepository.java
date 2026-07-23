package com.healthclaim.claim.shared.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.claim.shared.entity.ClaimAttachment;

public interface ClaimAttachmentRepository extends JpaRepository<ClaimAttachment, Long> {

    List<ClaimAttachment> findByClaimIdOrderByUploadedAtAsc(Long claimId);
}
