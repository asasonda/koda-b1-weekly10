package com.koda.kodaweekly9.ticket.attachments.dtos;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodaweekly9.ticket.attachments.models.TicketAttachment;

public record TicketAttachmentResponse(
        UUID id,
        long productId,
        String originalFilename,
        String contentType,
        long fileSize,
        Instant createdAt
) {
    public static TicketAttachmentResponse from(TicketAttachment attachment){
        return new TicketAttachmentResponse(
            attachment.id(), 
            attachment.ticketId(), 
            attachment.originalFilename(), 
            attachment.contentType(), 
            attachment.fileSize(), 
            attachment.createAt());
    }
}
