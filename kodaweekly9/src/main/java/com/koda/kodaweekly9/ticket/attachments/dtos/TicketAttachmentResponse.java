package com.koda.kodaweekly9.ticket.attachments.dtos;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodaweekly9.ticket.attachments.models.TicketAttachment;

public record TicketAttachmentResponse(
        Long id,
        Long ticketId,
        Long commentId,
        Long uploadedById,
        String uploadedByName,
        String originalFilename,
        String contentType,
        String fileExtension,
        long fileSize,
        Instant createdAt
) {
    public static TicketAttachmentResponse from(TicketAttachment attachment) {
        return new TicketAttachmentResponse(
                attachment.getId(),
                attachment.getTicket().getId(),
                attachment.getCommentId(),
                attachment.getUploadedBy().getId(),
                attachment.getUploadedBy().getFullName(),
                attachment.getOriginalFilename(),
                attachment.getContentType(),
                attachment.getFileExtension(),
                attachment.getFileSize(),
                attachment.getCreatedAt()
        );
    }
}
