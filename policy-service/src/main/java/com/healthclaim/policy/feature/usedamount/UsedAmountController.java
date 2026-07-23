package com.healthclaim.policy.feature.usedamount;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthclaim.policy.feature.usedamount.dto.UpdateUsedAmountRequest;
import com.healthclaim.policy.feature.usedamount.dto.UpdateUsedAmountResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/policies")
@RequiredArgsConstructor
public class UsedAmountController {

    private final UsedAmountService usedAmountService;

    @PatchMapping("/{policyNumber}/used-amount")
    public UpdateUsedAmountResponse addUsedAmount(
            @PathVariable String policyNumber,
            @Valid @RequestBody UpdateUsedAmountRequest request) {
        return usedAmountService.addUsedAmount(policyNumber, request);
    }
}
