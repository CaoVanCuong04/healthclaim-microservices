package com.healthclaim.claim.feature.detail;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthclaim.claim.feature.detail.dto.ClaimDetailResponse;

@RestController
@RequestMapping("/api/v1/claims")
public class ClaimDetailController {

    private final ClaimDetailService claimDetailService;

    public ClaimDetailController(ClaimDetailService claimDetailService) {
        this.claimDetailService = claimDetailService;
    }

    @GetMapping("/{claimCode}")
    public ResponseEntity<ClaimDetailResponse> getDetail(@PathVariable String claimCode) {
        ClaimDetailResponse response = claimDetailService.getDetail(claimCode);
        return ResponseEntity.ok(response);
    }
}
