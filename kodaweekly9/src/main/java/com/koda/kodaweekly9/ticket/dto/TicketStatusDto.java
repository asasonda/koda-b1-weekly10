package com.koda.kodaweekly9.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketStatusDto {
    public record AssignTicketRequest(
        @NotNull(message = "Assignee ID wajib diisi")
        Long assigneeId
    ) {}

    public record HoldTicketRequest(
        @NotBlank(message = "Alasan pending wajib diisi")
        String pendingReason
    ) {}

    public record ResolveTicketRequest(
        @NotBlank(message = "Resolution summary wajib diisi")
        String resolutionSummary
    ) {}

    public record CancelTicketRequest(
        @NotBlank(message = "Cancellation reason wajib diisi")
        String cancellationReason
    ) {}
}
