package com.koda.kodaweekly9.ticket.attachments.repositories;

import java.util.Optional;
import java.util.UUID;

import com.koda.kodaweekly9.ticket.attachments.models.TicketAttachment;

public interface AttachmentRepository {
    boolean insertIfAbsent(TicketAttachment attachment);
    Optional<TicketAttachment> findById(UUID fileId);
}
