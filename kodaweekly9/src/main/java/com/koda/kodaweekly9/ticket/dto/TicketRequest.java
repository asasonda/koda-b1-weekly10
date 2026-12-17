package com.koda.kodaweekly9.ticket.dto;


import com.koda.kodaweekly9.ticket.models.TicketPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TicketRequest(
    @NotBlank(message = "Ticket Number is Required")
    @Size(max = 100, message = "Max karakter report number 100")
    String ticketNumber,

    @NotNull(message = "requesterId is required")
    @Positive(message = "id harus positive")
    long requesterId,

    @NotNull(message = "categoryId is Required")
    @Positive
    long categoryId,

    @NotNull(message = "SupportTeamId is Required")
    @Positive
    long supportTeamId,

    @Positive
    long assigneeId,

    @NotBlank(message = "Title is required")
    String title
) {
}
