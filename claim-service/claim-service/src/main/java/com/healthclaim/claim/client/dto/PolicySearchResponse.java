package com.healthclaim.claim.client.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PolicySearchResponse {

    private String policyNumber;

    private String cccd;

    private String productName;

    private LocalDate startDate;

    private InsuredCustomer insuredCustomer;

    private List<Coverage> coverages;

    private BigDecimal coverageLimit;

    private BigDecimal remainingLimit;

    private boolean isValidAtIncidentDate;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InsuredCustomer {
        private String name;
        private String identificationNo;
        private String email;
        private String phone;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Coverage {
        private String coverageCode;
    }
}
