package com.healthclaim.policy.feature.usedamount;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthclaim.policy.feature.usedamount.dto.UpdateUsedAmountRequest;
import com.healthclaim.policy.feature.usedamount.dto.UpdateUsedAmountResponse;
import com.healthclaim.policy.shared.entity.Policy;
import com.healthclaim.policy.shared.exception.LimitExceededException;
import com.healthclaim.policy.shared.exception.PolicyNotFoundException;
import com.healthclaim.policy.shared.repository.PolicyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsedAmountService {

    private final PolicyRepository policyRepository;

    @Transactional
    public UpdateUsedAmountResponse addUsedAmount(String policyNumber, UpdateUsedAmountRequest request) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found for: " + policyNumber));

        BigDecimal newUsedAmount = policy.getUsedAmount().add(request.getAmount());

        if (newUsedAmount.compareTo(policy.getCoverageLimit()) > 0) {
            throw new LimitExceededException("Số tiền duyệt vượt quá hạn mức còn lại của hợp đồng");
        }

        policy.setUsedAmount(newUsedAmount);
        policyRepository.save(policy);

        return UpdateUsedAmountResponse.builder()
                .policyNumber(policy.getPolicyNumber())
                .coverageLimit(policy.getCoverageLimit())
                .usedAmount(newUsedAmount)
                .remainingLimit(policy.getCoverageLimit().subtract(newUsedAmount))
                .build();
    }
}
