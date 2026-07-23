package com.healthclaim.policy.shared.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "insured_customer")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsuredCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", unique = true)
    private Policy policy;

    private String insuredCustomerName;

    private String identificationNo;

    private LocalDate dateOfBirth;

    private String gender;

    private String phone;

    private String email;

    private String address;
}
