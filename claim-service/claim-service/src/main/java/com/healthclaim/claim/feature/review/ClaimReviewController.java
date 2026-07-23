package com.healthclaim.claim.feature.review;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthclaim.claim.feature.review.dto.ClaimApproveRequest;
import com.healthclaim.claim.feature.review.dto.ClaimReviewRequest;
import com.healthclaim.claim.feature.review.dto.ClaimReviewResponse;

@RestController
@RequestMapping("/api/v1/claims")
public class ClaimReviewController {

    private final ClaimReviewService claimReviewService;

    public ClaimReviewController(ClaimReviewService claimReviewService) {
        this.claimReviewService = claimReviewService;
    }

    @PostMapping("/{claimCode}/reject")
    public ResponseEntity<ClaimReviewResponse> reject(@PathVariable String claimCode,
            @Valid @RequestBody ClaimReviewRequest request) {
        ClaimReviewResponse response = claimReviewService.reject(claimCode, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{claimCode}/request-more-info")
    public ResponseEntity<ClaimReviewResponse> requestMoreInfo(@PathVariable String claimCode,
            @Valid @RequestBody ClaimReviewRequest request) {
        ClaimReviewResponse response = claimReviewService.requestMoreInfo(claimCode, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{claimCode}/approve")
    public ResponseEntity<ClaimReviewResponse> approve(@PathVariable String claimCode,
            @RequestBody ClaimApproveRequest request) {
        ClaimReviewResponse response = claimReviewService.approve(claimCode, request);
        return ResponseEntity.ok(response);
    }
}
