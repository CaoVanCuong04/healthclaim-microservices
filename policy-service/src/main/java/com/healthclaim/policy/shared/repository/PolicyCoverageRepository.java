package com.healthclaim.policy.shared.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.policy.shared.entity.PolicyCoverage;

public interface PolicyCoverageRepository extends JpaRepository<PolicyCoverage, Long> {
}
