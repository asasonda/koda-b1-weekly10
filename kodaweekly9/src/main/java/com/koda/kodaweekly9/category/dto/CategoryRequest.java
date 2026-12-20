package com.koda.kodaweekly9.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotNull(message = "Support team Id is required")
    @Positive
    long supportTeamId,

    @NotBlank(message = "Category Name is required")
    @Size(max = 120, message = "Max is 120 karakter")
    String name,

    @Size(max = 500, message = "Max is 500 karakter")
    String description
) {}
