package com.minadjeric.insurance.dto;

import com.minadjeric.insurance.model.ClientTier;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClientResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate dateOfBirth,
        BigDecimal totalPremium,
        ClientTier tier
) {
}
