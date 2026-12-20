package com.koda.kodaweekly9.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
    @NotNull(message = "Support Team Id is required")
    long supportTeamId,

    @NotBlank(message = "Name is required")
    @Size(max = 120, message = "Max karakter 120")
    String name,

    @Size(max = 500, message = "Max description 500 karakter")
    String description,

    @NotNull(message = "Activated Category is required")
    Boolean isActive
) {}
