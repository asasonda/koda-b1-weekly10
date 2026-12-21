package com.koda.kodaweekly9.ticketcomment.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaweekly9.ticketcomment.dto.TicketCommentRequest;
import com.koda.kodaweekly9.ticketcomment.dto.TicketCommentResponse;
import com.koda.kodaweekly9.ticketcomment.service.TicketCommentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/ticket/{ticketId}/comments")
@RequiredArgsConstructor
public class TicketCommentController {
    private final TicketCommentService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('REQUESTER', 'AGENT', 'SUPERVISOR')")
    public TicketCommentResponse create(
            @PathVariable Long ticketId,
            @Valid @RequestBody TicketCommentRequest request
    ) {
        return service.create(ticketId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('REQUESTER', 'AGENT', 'SUPERVISOR')")
    public Page<TicketCommentResponse> findAll(
            @PathVariable Long ticketId,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return service.findAll(ticketId, pageable);
    }
}
