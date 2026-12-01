package com.chubb.claims.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record DecisionRequest(
        @NotNull Long officerId,
        @NotBlank @Size(max = 1000) String reason,
        @DecimalMin("0.00") BigDecimal approvedAmount
) {}
