package com.idfinance.credit_scoring_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanApplicationRequest(
        @NotNull @Min(0) @Max(150) Integer age,
        @NotBlank @Size(min = 2, max = 3) String country,
        @NotBlank String city,
        @NotBlank String gender
) {
}