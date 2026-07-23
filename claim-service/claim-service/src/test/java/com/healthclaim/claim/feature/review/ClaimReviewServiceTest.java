package com.healthclaim.claim.feature.review;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.healthclaim.claim.client.PolicyServiceClient;
import com.healthclaim.claim.feature.review.dto.ClaimReviewRequest;
import com.healthclaim.claim.shared.entity.Claim;
import com.healthclaim.claim.shared.enums.ClaimStatus;
import com.healthclaim.claim.shared.exception.InvalidRequestException;
import com.healthclaim.claim.shared.repository.ClaimHistoryRepository;
import com.healthclaim.claim.shared.repository.ClaimRepository;

class ClaimReviewServiceTest {

    @Test
    void reject_shouldThrowWhenRejectionCodeMissing() {
        ClaimRepository claimRepository = mock(ClaimRepository.class);
        ClaimHistoryRepository claimHistoryRepository = mock(ClaimHistoryRepository.class);
        PolicyServiceClient policyServiceClient = mock(PolicyServiceClient.class);
        ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
        ClaimReviewService service = new ClaimReviewService(
                claimRepository,
                claimHistoryRepository,
                policyServiceClient,
                applicationEventPublisher);

        Claim claim = Claim.builder()
                .claimCode("HSBT_001")
                .status(ClaimStatus.UNDER_REVIEW)
                .build();
        when(claimRepository.findByClaimCode("HSBT_001")).thenReturn(Optional.of(claim));

        ClaimReviewRequest request = new ClaimReviewRequest();
        request.setReasonDetail("Hồ sơ không phù hợp");
        request.setReviewedBy("reviewer");

        assertThrows(InvalidRequestException.class, () -> service.reject("HSBT_001", request));
    }
}
