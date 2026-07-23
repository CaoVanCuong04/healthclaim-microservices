package com.healthclaim.policy.shared.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.healthclaim.policy.shared.entity.Policy;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    @Query("SELECT p FROM Policy p WHERE p.status = com.healthclaim.policy.shared.enums.PolicyStatus.ACTIVE "
            + "AND (p.policyNumber = :q OR p.cccd = :q) ORDER BY p.startDate DESC")
    List<Policy> findActiveByPolicyNumberOrCccd(@Param("q") String q);

    Optional<Policy> findByPolicyNumber(String policyNumber);
}
