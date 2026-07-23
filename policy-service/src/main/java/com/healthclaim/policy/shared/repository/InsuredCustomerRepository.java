package com.healthclaim.policy.shared.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.policy.shared.entity.InsuredCustomer;

public interface InsuredCustomerRepository extends JpaRepository<InsuredCustomer, Long> {
}
