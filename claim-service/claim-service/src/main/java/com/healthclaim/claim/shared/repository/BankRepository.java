package com.healthclaim.claim.shared.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthclaim.claim.shared.entity.Bank;

public interface BankRepository extends JpaRepository<Bank, Integer> {
}
