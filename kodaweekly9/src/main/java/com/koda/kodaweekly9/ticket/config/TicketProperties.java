package com.koda.kodaweekly9.ticket.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Validated
@ConfigurationProperties(prefix = "kodaweekly9.ticket")
public record TicketProperties(
    @Min(10)
    @Max(100)
    int maxPageSize
){}
