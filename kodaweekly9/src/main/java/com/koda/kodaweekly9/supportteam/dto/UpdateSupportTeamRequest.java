package com.koda.kodaweekly9.supportteam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSupportTeamRequest(
    @NotBlank(message = "Name is Required")
    @Size(min = 4, max = 120, message = "Name min karakter 4 & max 120")
    String name,

    @Size(max = 500, message = "Message maksimal 500 karakter")
    String description,

    @NotNull(message = "Status active is require")
    Boolean isActive
) {
    
}
