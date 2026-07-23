package com.healthclaim.policy.shared.entity;

import java.math.BigDecimal;

import com.healthclaim.policy.shared.enums.LimitType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "policy_coverage_benefit")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicyCoverageBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_coverage_id")
    private PolicyCoverage policyCoverage;

    private String benefitCode;

    private String benefitName;

    private BigDecimal limitAmount;

    @Enumerated(EnumType.STRING)
    private LimitType limitType;

    private BigDecimal usedAmount;

    private Boolean waitingPeriodFlag;

    private Integer waitingPeriodDays;

    private Boolean deductibleApplicableFlag;

    private BigDecimal deductibleAmount;
}
