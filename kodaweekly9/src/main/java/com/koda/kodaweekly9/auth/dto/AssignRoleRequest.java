package com.koda.kodaweekly9.auth.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public class AssignRoleRequest{

    public record addRoleRequest(
        @NotBlank(message = "Nama Role is required")
        String roleName
    ) {}

    public record replaceRolesRequest(
        @NotEmpty
        List<@NotBlank String> roles
    ) {}
}
