package com.koda.kodaweekly9.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 0, max = 120, message = "Username max 120 karakter")
    String userName,

    @NotBlank(message = "Fullname is required")
    @Size(max = 120, message = "fullname max 120 karakter")
    String fullName,

    @Email(message = "Harus format email")
    @NotBlank(message = "Email is required")
    @Size(max = 120, message = "Email max 120 karakter")
    String email,

    @Size(max = 14, message = "Sesuaikan nomor phone")
    String phone
){}
