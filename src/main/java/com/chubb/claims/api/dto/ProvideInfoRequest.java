package com.chubb.claims.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProvideInfoRequest(@NotNull Long claimantId, @NotBlank @Size(max = 2000) String message)
{

}
