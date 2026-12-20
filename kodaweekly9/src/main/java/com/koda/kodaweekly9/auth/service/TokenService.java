package com.koda.kodaweekly9.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.koda.kodaweekly9.auth.config.JwtProperties;
import com.koda.kodaweekly9.auth.dto.auth.TokenResponse;
import com.koda.kodaweekly9.auth.security.AppUserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenService {
    private final JwtEncoder encoder;
    private final JwtProperties properties;

    public TokenResponse issue(AppUserPrincipal principal){
        var now = Instant.now();
        var lifetime = Duration.ofMinutes(properties.ttlMinutes());
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        var claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(principal.getUserId().toString())
                .audience(List.of(properties.audience()))
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .claim("roles", principal.getRoleName()).build();
        
        var parameters = JwtEncoderParameters.from(header, claims);
        var token = encoder.encode(parameters).getTokenValue();
        return new TokenResponse(token, "Bearer", lifetime.toSeconds());
    }
}
