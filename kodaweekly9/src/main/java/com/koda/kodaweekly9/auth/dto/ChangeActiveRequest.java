package com.koda.kodaweekly9.auth.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeActiveRequest(
    @NotNull(message = "Status is required")
    Boolean active
) {}
