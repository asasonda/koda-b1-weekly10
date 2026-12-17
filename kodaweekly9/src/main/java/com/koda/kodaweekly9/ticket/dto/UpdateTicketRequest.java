package com.koda.kodaweekly9.ticket.dto;

import com.koda.kodaweekly9.ticket.models.TicketPriority;
import com.koda.kodaweekly9.ticket.models.TicketStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(
    @NotBlank(message = "Report Number is Required")
    @Size(max = 100, message = "Max karakter report number 100")
    String reportNumber,

    @NotBlank(message = "title is required")
    @Size(max = 120, message = "Max karakter 120 pada title")
    String title,

    @NotBlank(message = "description is Required")
    @Size(max = 255, message = "Max karakter 255 pada description")
    String description,

    @NotBlank(message = "Reporter is Required")
    @Size(max = 100, message = "Max karakter reported 100")
    String reporter,

    @NotBlank(message = "Category is Required")
    @Size(max = 100, message = "Max karakter category 100")
    String category,

    @NotNull(message = "gunakan pilihan PRIORITY/LOW/MEDIUM/HIGH/CRITICAL")
    TicketPriority priority,

    @NotNull(message = "Status wajib diisi")
    TicketStatus status
){}
