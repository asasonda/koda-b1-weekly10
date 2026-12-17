package com.koda.kodaweekly9.category.dto;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.category.models.Category;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;

public record CategoryResponse(
    long id,
    SupportTeam supportTeam,
    String name,
    String description,
    Boolean isActive,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getSupportTeam(),
            category.getName(),
            category.getDescription(),
            category.getIsActive(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }
}
