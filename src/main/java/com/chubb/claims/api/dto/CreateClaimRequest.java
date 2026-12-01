package com.chubb.claims.api.dto;

import com.chubb.claims.domain.ClaimType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateClaimRequest(
        @NotNull Long claimantId,
        @NotNull ClaimType claimType,
        @NotBlank @Size(min = 2, max = 10) String market,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.00") BigDecimal estimatedLoss
) {}
