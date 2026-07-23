package com.healthclaim.policy.feature.search;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.healthclaim.policy.feature.search.dto.PolicySearchResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/policies")
@RequiredArgsConstructor
public class PolicySearchController {

    private final PolicySearchService policySearchService;

    @GetMapping("/search")
    public PolicySearchResponse search(
            @RequestParam String q,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate incidentDate) {
        return policySearchService.search(q, incidentDate);
    }
}
