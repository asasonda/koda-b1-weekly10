package com.koda.kodaweekly9.ticket.dto;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.ticket.models.TicketPriority;
import com.koda.kodaweekly9.ticket.models.TicketStatus;
import com.koda.kodaweekly9.ticket.models.TicketType;

public record TicketDetailResponse(
        long id,
        String ticketNumber,
        String requesterName,
        String categoryName,
        Long supportTeamId,
        String supportTeamName,
        Long assigneeId,
        String assigneeName,
        String title,
        String description,
        TicketType ticketType,
        TicketPriority priority,
        TicketStatus status,
        String pendingReason,
        String resolutionSummary,
        String cancellationReason,
        OffsetDateTime assignedAt,
        OffsetDateTime startedAt,
        OffsetDateTime resolvedAt,
        OffsetDateTime closedAt,
        OffsetDateTime cancelledAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static TicketDetailResponse from(Ticket ticket) {
        return new TicketDetailResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getRequester().getFullName(),
                ticket.getCategory().getName(),
                ticket.getSupportTeam().getId(),
                ticket.getSupportTeam().getName(),
                ticket.getAssignee() != null ? ticket.getAssignee().getId() : null,
                ticket.getAssignee() != null ? ticket.getAssignee().getFullName() : null,
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getTicketType(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getPendingReason(),
                ticket.getResolutionSummary(),
                ticket.getCancellationReason(),
                ticket.getAssignedAt(),
                ticket.getStartedAt(),
                ticket.getResolvedAt(),
                ticket.getClosedAt(),
                ticket.getCancelledAt(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt());
    }
}
