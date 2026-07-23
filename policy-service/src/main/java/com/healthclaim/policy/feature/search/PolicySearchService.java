package com.healthclaim.policy.feature.search;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthclaim.policy.feature.search.dto.BenefitResponse;
import com.healthclaim.policy.feature.search.dto.CoverageResponse;
import com.healthclaim.policy.feature.search.dto.InsuredCustomerResponse;
import com.healthclaim.policy.feature.search.dto.PolicySearchResponse;
import com.healthclaim.policy.shared.entity.InsuredCustomer;
import com.healthclaim.policy.shared.entity.Policy;
import com.healthclaim.policy.shared.entity.PolicyCoverage;
import com.healthclaim.policy.shared.entity.PolicyCoverageBenefit;
import com.healthclaim.policy.shared.enums.PolicyStatus;
import com.healthclaim.policy.shared.exception.PolicyNotFoundException;
import com.healthclaim.policy.shared.repository.PolicyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PolicySearchService {

    private final PolicyRepository policyRepository;

    public PolicySearchResponse search(String q, LocalDate incidentDate) {
        Policy policy = policyRepository.findActiveByPolicyNumberOrCccd(q).stream()
                .findFirst()
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found for: " + q));

        return toResponse(policy, incidentDate);
    }

    private PolicySearchResponse toResponse(Policy policy, LocalDate incidentDate) {
        boolean validAtIncidentDate = policy.getStatus() == PolicyStatus.ACTIVE
                && !incidentDate.isBefore(policy.getStartDate())
                && !incidentDate.isAfter(policy.getEndDate());

        return PolicySearchResponse.builder()
                .id(policy.getId())
                .policyNumber(policy.getPolicyNumber())
                .cccd(policy.getCccd())
                .customerName(policy.getCustomerName())
                .productCode(policy.getProductCode())
                .productName(policy.getProductName())
                .coverageLimit(policy.getCoverageLimit())
                .usedAmount(policy.getUsedAmount())
                .remainingLimit(policy.getCoverageLimit().subtract(policy.getUsedAmount()))
                .startDate(policy.getStartDate())
                .endDate(policy.getEndDate())
                .status(policy.getStatus())
                .createdAt(policy.getCreatedAt())
                .validAtIncidentDate(validAtIncidentDate)
                .insuredCustomer(toInsuredCustomerResponse(policy.getInsuredCustomer()))
                .coverages(policy.getCoverages().stream().map(this::toCoverageResponse).toList())
                .build();
    }

    private InsuredCustomerResponse toInsuredCustomerResponse(InsuredCustomer customer) {
        if (customer == null) {
            return null;
        }
        return InsuredCustomerResponse.builder()
                .name(customer.getInsuredCustomerName())
                .identificationNo(customer.getIdentificationNo())
                .dateOfBirth(customer.getDateOfBirth())
                .gender(customer.getGender())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .address(customer.getAddress())
                .build();
    }

    private CoverageResponse toCoverageResponse(PolicyCoverage coverage) {
        return CoverageResponse.builder()
                .id(coverage.getId())
                .coverageCode(coverage.getCoverageCode())
                .coverageName(coverage.getCoverageName())
                .limitAmount(coverage.getLimitAmount())
                .sumInsuredAmount(coverage.getSumInsuredAmount())
                .benefits(coverage.getBenefits().stream().map(this::toBenefitResponse).toList())
                .build();
    }

    private BenefitResponse toBenefitResponse(PolicyCoverageBenefit benefit) {
        return BenefitResponse.builder()
                .id(benefit.getId())
                .benefitCode(benefit.getBenefitCode())
                .benefitName(benefit.getBenefitName())
                .limitAmount(benefit.getLimitAmount())
                .limitType(benefit.getLimitType())
                .usedAmount(benefit.getUsedAmount())
                .waitingPeriodFlag(benefit.getWaitingPeriodFlag())
                .waitingPeriodDays(benefit.getWaitingPeriodDays())
                .deductibleApplicableFlag(benefit.getDeductibleApplicableFlag())
                .deductibleAmount(benefit.getDeductibleAmount())
                .build();
    }
}
