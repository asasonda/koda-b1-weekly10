package com.koda.kodaweekly9.ticket.attachments.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodaweekly9.ticket.attachments.dtos.TicketAttachmentResponse;
import com.koda.kodaweekly9.ticket.attachments.services.TicketAttachmentService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Profile("dev")
@Tag(name = "Ticket Attachment", description = "Ticket Upload and Download API")
@RestController
@RequestMapping("/api/v1/ticket/{ticketId}/attachments")
@RequiredArgsConstructor
public class TicketAttachmentController {
    private final TicketAttachmentService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('REQUESTER','AGENT','SUPERVISOR','ADMIN')")
    public ResponseEntity<TicketAttachmentResponse> upload(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long commentId
    ) {
        var attachment = service.upload(ticketId, commentId, file);

        URI location = UriComponentsBuilder
                .fromPath("/api/v1/ticket/{ticketId}/attachments/{attachmentId}/download")
                .buildAndExpand(ticketId, attachment.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(TicketAttachmentResponse.from(attachment));
    }

    @GetMapping("/{attachmentId}/download")
    @PreAuthorize("hasAnyRole('REQUESTER','AGENT','SUPERVISOR','ADMIN')")
    public ResponseEntity<Resource> download(
            @PathVariable Long ticketId,
            @PathVariable Long attachmentId
    ) {
        var result = service.download(ticketId, attachmentId);
        var metadata = result.metadata();

        String disposition = ContentDisposition
                .attachment()
                .filename(
                        metadata.getOriginalFilename(),
                        StandardCharsets.UTF_8
                )
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                .contentLength(metadata.getFileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore())
                .body(result.resource());
    }
}