package com.koda.kodaweekly9.ticket.dto;

import com.koda.kodaweekly9.ticket.models.TicketPriority;
import com.koda.kodaweekly9.ticket.models.TicketStatus;
import com.koda.kodaweekly9.ticket.models.TicketType;

public record TicketListResponse(
    Long id,
    String ticketNumber,
    String title,
    String requesterName,
    String categoryName,
    String supportTeamName,
    String assigneeName,
    TicketType ticketType,
    TicketPriority priority,
    TicketStatus status
) {}
