package com.koda.kodaweekly9.supportteammember.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class STMRequest {
    
    public record CreateStmRequest(
        @NotNull(message = "Support Team Id is Required")
        @Positive
        long supportTeamId,

        @NotNull(message = "userTeamId is required")
        @Positive
        long userId,

        @NotBlank(message = "member Role is required")
        String memberRole
    ){}

    public record UpdateStmRequest(
        @NotNull(message = "Support Team Id is Required")
        @Positive
        long supportTeamId,

        @NotNull(message = "userTeamId is required")
        @Positive
        long userId,

        @NotBlank(message = "member Role is required")
        String memberRole
    ) {}

    public record ChangeActiveRequest(
        @NotNull(message = "field Active is required")
        Boolean active
    ) {}

    public record UpdateMemberRoleRequest(
        @NotBlank String memberRole
    ) {}

}
