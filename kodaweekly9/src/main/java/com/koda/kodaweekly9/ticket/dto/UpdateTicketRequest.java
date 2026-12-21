package com.koda.kodaweekly9.ticket.dto;

import com.koda.kodaweekly9.ticket.models.TicketPriority;
import com.koda.kodaweekly9.ticket.models.TicketType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(
    @NotNull(message = "Category ID wajib diisi")
    Long categoryId,

    @NotBlank(message = "Title wajib diisi")
    @Size(max = 100, message = "Title maksimal 100 karakter")
    String title,

    @NotBlank(message = "Description wajib diisi")
    String description,

    @NotNull(message = "Ticket type wajib diisi")
    TicketType ticketType,
    
    @NotNull(message = "Priority wajib diisi")
    TicketPriority priority
){}