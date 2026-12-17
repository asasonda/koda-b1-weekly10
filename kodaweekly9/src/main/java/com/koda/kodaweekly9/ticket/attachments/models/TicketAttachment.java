package com.koda.kodaweekly9.ticket.attachments.models;

import java.time.Instant;
import java.util.UUID;

public record TicketAttachment(
        UUID id,
        long ticketId,
        String originalFilename,
        String contentType,
        long fileSize,
        Instant createAt
){}
