package com.chubb.claims.api.dto;

import jakarta.validation.constraints.NotNull;

public record AssignClaimRequest(@NotNull Long officerId, @NotNull Long managerId)
{

}
