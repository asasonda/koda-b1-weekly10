package com.koda.kodaweekly9.ticketcomment.dto;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.ticketcomment.models.TicketComment;

public record TicketCommentResponse(
    Long id,
    Long ticketId,
    Long authorId,
    String authorName,
    String content,
    boolean isInternal,
    OffsetDateTime createdAt
) {
    public static TicketCommentResponse from(TicketComment comment) {
        return new TicketCommentResponse(
            comment.getId(),
            comment.getTicket().getId(),
            comment.getAuthor().getId(),
            comment.getAuthor().getFullName(),
            comment.getContent(),
            comment.isInternal(),
            comment.getCreatedAt()
        );
    }
}
