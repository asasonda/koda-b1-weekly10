package com.koda.kodaweekly9.ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaweekly9.ticket.attachments.models.TicketAttachment;

public interface AttachmentRepository extends JpaRepository<TicketAttachment, Long> {
    @EntityGraph(attributePaths = {"uploadedBy"})
    Page<TicketAttachment> findByTicket_IdOrderByCreatedAtDesc(
            Long ticketId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"uploadedBy"})
    Optional<TicketAttachment> findByIdAndTicket_Id(
            Long id,
            Long ticketId
    );

    Optional<TicketAttachment> findByStoredFilename(
            String storedFilename
    );

    @EntityGraph(attributePaths = {"uploadedBy"})
    Page<TicketAttachment> findByCommentIdOrderByCreatedAtAsc(
            Long commentId,
            Pageable pageable
    );
}
