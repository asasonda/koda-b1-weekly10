package com.koda.kodaweekly9.ticket.attachments.models;

import java.time.Instant;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.ticket.models.Ticket;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "ticket_attachments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Column(name = "comment_id")
    private Long commentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private AppUser uploadedBy;

    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false, unique = true)
    private String storedFilename;

    @Column(name = "storage_path", nullable = false)
    private String storagePath;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(name = "file_extension", nullable = false)
    private String fileExtension;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "checksum")
    private String checksum;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public TicketAttachment(
            Ticket ticket,
            Long commentId,
            AppUser uploadedBy,
            String originalFilename,
            String storedFilename,
            String storagePath,
            String contentType,
            String fileExtension,
            long fileSize,
            String checksum
    ) {
        this.ticket = ticket;
        this.commentId = commentId;
        this.uploadedBy = uploadedBy;
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.storagePath = storagePath;
        this.contentType = contentType;
        this.fileExtension = fileExtension;
        this.fileSize = fileSize;
        this.checksum = checksum;
        this.createdAt = Instant.now();
    }
}