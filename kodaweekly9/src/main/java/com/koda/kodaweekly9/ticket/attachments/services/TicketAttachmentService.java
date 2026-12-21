package com.koda.kodaweekly9.ticket.attachments.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.storage.config.FileStorageProperties;
import com.koda.kodaweekly9.storage.exception.AttachmentException;
import com.koda.kodaweekly9.storage.services.FileStorageService;
import com.koda.kodaweekly9.storage.services.FileValidationService;
import com.koda.kodaweekly9.supportteammember.repository.SupportTeamMemberRepository;
import com.koda.kodaweekly9.ticket.attachments.models.AttachmentDownload;
import com.koda.kodaweekly9.ticket.attachments.models.TicketAttachment;
import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.ticket.repository.TicketRepository;
import com.koda.kodaweekly9.ticketcomment.models.TicketComment;
import com.koda.kodaweekly9.ticketcomment.repository.TicketCommentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketAttachmentService {
    
    private final TicketRepository ticketRepository;
    private final AppUserRepository userRepository;
    private final TicketCommentRepository commentRepository;
    private final SupportTeamMemberRepository memberRepository;

    private final AttachmentMetadataService metadataService;
    private final FileValidationService validationService;
    private final FileStorageService storageService;
    private final FileStorageProperties properties;

    private final Semaphore processingPermits = new Semaphore(4);

    public TicketAttachment upload(long ticketId, MultipartFile file) {
        return upload(ticketId, null, file);
    }

    @Transactional
    public TicketAttachment upload(
            long ticketId,
            Long commentId,
            MultipartFile file
    ) {
        Long userId = getCurrentUserId();

        AppUser uploader = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User tidak ditemukan"
                ));

        validateActiveUser(uploader);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket tidak ditemukan"
                ));

        List<String> roles = uploader.roleName();

        validateTicketAccess(ticket, userId, roles);

        if (commentId != null) {
            TicketComment comment = findComment(commentId);

            validateCommentTicket(comment, ticketId);

            if (comment.isInternal()
                    && !canAccessInternal(ticket, userId, roles)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Tidak memiliki akses ke internal note"
                );
            }
        }

        var allowedType = validationService.validateRequest(file);

        if (!processingPermits.tryAcquire()) {
            throw new AttachmentException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "File processing is busy. Please try again later"
            );
        }

        Path stagedFile = null;

        try {
            stagedFile = Files.createTempFile(
                    "kodadesk-upload-",
                    ".tmp"
            );

            long actualSize = copyBounded(file, stagedFile);

            validationService.validateContent(
                    stagedFile,
                    allowedType
            );

            UUID fileId = UUID.randomUUID();

            String storedFilename = fileId.toString();

            String originalFilename = file.getOriginalFilename();

            String extension = originalFilename.substring(
                    originalFilename.lastIndexOf('.') + 1
            ).toLowerCase(java.util.Locale.ROOT);

            TicketAttachment attachment = new TicketAttachment(
                    ticket,
                    commentId,
                    uploader,
                    originalFilename,
                    storedFilename,
                    storedFilename,
                    allowedType.contentType(),
                    extension,
                    actualSize,
                    null
            );

            storageService.store(fileId, stagedFile);

            TicketAttachment savedAttachment =
                    metadataService.create(attachment);

            log.info(
                    "Attachment uploaded: attachmentId={}, fileId={}, ticketId={}, uploaderId={}, size={}",
                    savedAttachment.getId(),
                    fileId,
                    ticketId,
                    userId,
                    actualSize
            );

            return savedAttachment;

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to process attachment",
                    e
            );

        } finally {
            cleanup(stagedFile);
            processingPermits.release();
        }
    }

    @Transactional(readOnly = true)
    public AttachmentDownload download(
            long ticketId,
            Long attachmentId
    ) {
        Long userId = getCurrentUserId();

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User tidak ditemukan"
                ));

        validateActiveUser(user);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket tidak ditemukan"
                ));

        List<String> roles = user.roleName();

        validateTicketAccess(ticket, userId, roles);

        TicketAttachment attachment = metadataService.find(
                attachmentId,
                ticketId
        ).orElseThrow(() -> new AttachmentException(
                HttpStatus.NOT_FOUND,
                "Attachment not found"
        ));

        if (attachment.getCommentId() != null) {
            TicketComment comment = findComment(
                    attachment.getCommentId()
            );

            validateCommentTicket(comment, ticketId);

            if (comment.isInternal()
                    && !canAccessInternal(ticket, userId, roles)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Tidak memiliki akses ke attachment internal"
                );
            }
        }

        try {
            UUID fileId = UUID.fromString(
                    attachment.getStoredFilename()
            );

            Resource resource = storageService.load(fileId);

            return new AttachmentDownload(
                    attachment,
                    resource
            );

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to load attachment",
                    e
            );
        }
    }

    private TicketComment findComment(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Komentar tidak ditemukan"
                ));
    }

    private void validateCommentTicket(
            TicketComment comment,
            Long ticketId
    ) {
        if (!Long.valueOf(comment.getTicket().getId()).equals(ticketId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Komentar bukan milik ticket ini"
            );
        }
    }

    private Long getCurrentUserId() {
        String userId = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return Long.parseLong(userId);
    }

    private void validateActiveUser(AppUser user) {
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User tidak aktif"
            );
        }
    }

    private void validateTicketAccess(
            Ticket ticket,
            Long userId,
            List<String> roles
    ) {
        if (roles.contains("ADMIN")) {
            return;
        }

        if (roles.contains("REQUESTER")
                && Long.valueOf(ticket.getRequester().getId()).equals(userId)) {
            return;
        }

        if (roles.contains("AGENT")
                && ticket.getAssignee() != null
                && Long.valueOf(ticket.getAssignee().getId()).equals(userId)) {
            return;
        }

        if (roles.contains("SUPERVISOR")
                && memberRepository.existsBySupportTeam_IdAndUser_IdAndIsActiveTrue(
                        ticket.getSupportTeam().getId(),
                        userId
                )) {
            return;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Tidak memiliki akses ke ticket ini"
        );
    }

    private boolean canAccessInternal(
            Ticket ticket,
            Long userId,
            List<String> roles
    ) {
        if (roles.contains("AGENT")) {
            return ticket.getAssignee() != null
                    && Long.valueOf(ticket.getAssignee().getId()).equals(userId);
        }

        if (roles.contains("SUPERVISOR")) {
            return memberRepository.existsBySupportTeam_IdAndUser_IdAndIsActiveTrue(
                    ticket.getSupportTeam().getId(),
                    userId
            );
        }

        return false;
    }

    private long copyBounded(
            MultipartFile file,
            Path destination
    ) throws IOException {
        long total = 0;
        long maximum = properties.maxFileSizeBytes();

        try (
                InputStream input = file.getInputStream();
                OutputStream output = Files.newOutputStream(destination)
        ) {
            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                if (bytesRead > maximum - total) {
                    throw new AttachmentException(
                            HttpStatus.CONTENT_TOO_LARGE,
                            "File exceeds maximum allowed size"
                    );
                }

                output.write(buffer, 0, bytesRead);
                total += bytesRead;
            }
        }

        if (total == 0) {
            throw new AttachmentException(
                    HttpStatus.BAD_REQUEST,
                    "File must not be empty"
            );
        }

        return total;
    }

    private void cleanup(Path stagedFile) {
        if (stagedFile == null) {
            return;
        }

        try {
            Files.deleteIfExists(stagedFile);
        } catch (IOException e) {
            log.warn(
                    "Unable to clean upload staging file",
                    e
            );
        }
    }
}
