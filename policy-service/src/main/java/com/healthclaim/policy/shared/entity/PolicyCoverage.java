package com.healthclaim.policy.shared.entity;

import java.math.BigDecimal;
import java.util.List;

import com.healthclaim.policy.shared.enums.CoverageCode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "policy_coverage")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicyCoverage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @Enumerated(EnumType.STRING)
    private CoverageCode coverageCode;

    private String coverageName;

    private BigDecimal limitAmount;

    private BigDecimal sumInsuredAmount;

    @OneToMany(mappedBy = "policyCoverage", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PolicyCoverageBenefit> benefits;
}
