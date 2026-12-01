package com.chubb.claims.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActionRequest(@NotNull Long actorId, @Size(max = 1000) String comment)
{

}
