package com.healthclaim.claim.feature.submit.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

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
public class CreateClaimRequest {

    // Bước 1 - từ khoá đã dùng để tra HĐ ở Policy Service, dùng để validate lại
    @NotBlank
    private String q;

    // Bước 2 - thông tin sự cố
    @NotNull
    private LocalDate incidentDate;

    @NotBlank
    private String claimType;

    @NotBlank
    private String hospitalCode;

    private String hospitalName;

    private LocalDate hospitalizedDay;

    private LocalDate hospitalDischargeDate;

    @NotNull
    @Positive
    private BigDecimal requestedAmount;

    private String description;

    // Bước 4 - thông tin nhận tiền
    @NotBlank
    private String bankCode;

    @NotBlank
    private String bankName;

    @NotBlank
    private String bankAccountNumber;

    @NotBlank
    private String bankAccountHolder;
}
