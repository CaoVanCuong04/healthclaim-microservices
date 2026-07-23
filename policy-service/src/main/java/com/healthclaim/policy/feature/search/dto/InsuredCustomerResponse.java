package com.healthclaim.policy.feature.search.dto;

import java.time.LocalDate;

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
public class InsuredCustomerResponse {

    private String name;
    private String identificationNo;
    private LocalDate dateOfBirth;
    private String gender;
    private String phone;
    private String email;
    private String address;
}
