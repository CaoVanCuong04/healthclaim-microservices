package com.healthclaim.policy.shared.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.policy.shared.entity.PolicyCoverageBenefit;

public interface PolicyCoverageBenefitRepository extends JpaRepository<PolicyCoverageBenefit, Long> {
}
