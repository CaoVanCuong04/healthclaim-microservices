package com.healthclaim.claim.feature.submit;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.healthclaim.claim.feature.submit.dto.CreateClaimRequest;
import com.healthclaim.claim.feature.submit.dto.CreateClaimResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/claims")
public class ClaimSubmitController {

    private final ClaimSubmitService claimSubmitService;

    public ClaimSubmitController(ClaimSubmitService claimSubmitService) {
        this.claimSubmitService = claimSubmitService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CreateClaimResponse> submit(
            @Valid @RequestPart("data") CreateClaimRequest request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        CreateClaimResponse response = claimSubmitService.submit(request, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
