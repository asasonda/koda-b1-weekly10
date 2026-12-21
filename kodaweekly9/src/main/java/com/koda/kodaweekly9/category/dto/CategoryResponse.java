package com.koda.kodaweekly9.category.dto;

import com.koda.kodaweekly9.category.models.Category;

public record CategoryResponse(
    long id,
    String code,
    String name,
    String description,
    Boolean isActive,
    Long supportTeamId,
    String supportTeamCode,
    String supportTeamName
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getCode(),
            category.getName(),
            category.getDescription(),
            category.getIsActive(),
            category.getSupportTeam().getId(),
            category.getSupportTeam().getCode(),
            category.getSupportTeam().getName()
        );
    }
}
