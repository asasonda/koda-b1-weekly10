package com.koda.kodaweekly9.auth.dto.auth;

public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
    @Override
    public String toString(){
        return "TokenResponse[disembunyikan]";
    }
}
