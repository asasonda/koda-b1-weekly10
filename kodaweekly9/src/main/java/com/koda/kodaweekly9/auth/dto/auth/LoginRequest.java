package com.koda.kodaweekly9.auth.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @Email(message = "Harus sesuai format email")
    @NotBlank(message = "Email is required")
    String email,

    @NotBlank(message = "Password is required")
    String password
) {
    @Override
    public String toString(){
        return "LoginRequest[disembunyikan]";
    }
    
}
