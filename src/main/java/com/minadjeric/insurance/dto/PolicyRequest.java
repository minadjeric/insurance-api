package com.minadjeric.insurance.dto;

import com.minadjeric.insurance.model.PolicyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRequest(
        @NotBlank(message = "Policy number is required")
        String policyNumber,

        @NotNull(message = "Policy type is required")
        PolicyType type,

        @NotNull(message = "Premium is required")
        @Positive(message = "Premium must be a positive amount")
        BigDecimal premium,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @NotNull(message = "Client id is required")
        Long clientId
) {
}
