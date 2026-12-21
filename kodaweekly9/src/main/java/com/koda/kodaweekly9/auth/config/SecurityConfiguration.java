package com.koda.kodaweekly9.auth.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;

@EnableMethodSecurity
@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {
    @Bean
    JwtAuthenticationConverter rolConverter() {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, JwtAuthenticationConverter converter) throws Exception {
        return http
                .cors(withDefaults())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/v1/**"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rules -> rules
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/ticket",
                                "/api/v1/ticket/pagination",
                                "/api/v1/ticket/{id:[0-9]+}")
                        .permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()
                        .requestMatchers("/api/v1/support-team/**").authenticated()
                        .requestMatchers("/api/v1/category/**").authenticated()
                        .requestMatchers("/api/v1/users/**").authenticated()
                        .requestMatchers("/api/v1/support-team-member/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/v1/ticket").hasRole("REQUESTER")

                        .requestMatchers(HttpMethod.GET, "/api/v1/ticket")
                        .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/ticket/**")
                        .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR", "ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/assign").hasRole("SUPERVISOR")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/start").hasRole("AGENT")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/hold").hasRole("AGENT")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/continue").hasRole("AGENT")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/resolve").hasRole("AGENT")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/cancel")
                        .hasAnyRole("REQUESTER", "SUPERVISOR")

                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/reopen").hasRole("REQUESTER")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/*/confirm-resolution").hasRole("REQUESTER")

                        .requestMatchers(HttpMethod.PUT, "/api/v1/ticket/**").hasRole("REQUESTER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/ticket/*/comments")
                        .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/v1/ticket/*/comments")
                        .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR")

                        .requestMatchers(HttpMethod.POST, "/api/v1/ticket/*/attachments")
                        .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/ticket/*/attachments/*/download")
                        .hasAnyRole("REQUESTER", "AGENT", "SUPERVISOR", "ADMIN")

                        .anyRequest().denyAll())
                .exceptionHandling(errors -> errors.authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint()))
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }
}
