package com.koda.kodaweekly9.ticket.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.koda.kodaweekly9.auth.security.AppUserPrincipal;
import com.koda.kodaweekly9.common.dto.PageResponse;
import com.koda.kodaweekly9.ticket.dto.TicketDetailResponse;
import com.koda.kodaweekly9.ticket.dto.TicketListResponse;
import com.koda.kodaweekly9.ticket.dto.TicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketResponse;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.AssignTicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.CancelTicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.HoldTicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.ResolveTicketRequest;
import com.koda.kodaweekly9.ticket.dto.UpdateTicketRequest;
import com.koda.kodaweekly9.ticket.service.TicketService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Ticket", description = "Ticket Management Api")
@RestController
@RequestMapping("/api/v1/ticket")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService service;

    @PostMapping
    @PreAuthorize("hasRole('REQUESTER')")
    public ResponseEntity<TicketResponse> create(
            @Valid @RequestBody TicketRequest request) {

        TicketResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('REQUESTER', 'AGENT', 'SUPERVISOR', 'ADMIN')")
    public ResponseEntity<PageResponse<TicketListResponse>> findAll(
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/{ticketId}")
    @PreAuthorize("hasAnyRole('REQUESTER', 'AGENT', 'SUPERVISOR', 'ADMIN')")
    public ResponseEntity<TicketDetailResponse> findById(
            @PathVariable Long ticketId) {

        return ResponseEntity.ok(service.findById(ticketId));
    }

    @PutMapping("/{ticketId}")
    @PreAuthorize("hasRole('REQUESTER')")
    public ResponseEntity<TicketResponse> update(
            @PathVariable Long ticketId,
            @Valid @RequestBody UpdateTicketRequest request) {

        TicketResponse response = service.update(ticketId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{ticketId}/assign")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<TicketResponse> assign(
            @PathVariable Long ticketId,
            @Valid @RequestBody AssignTicketRequest request
    ) {
        return ResponseEntity.ok(service.assign(ticketId, request));
    }

    @PutMapping("/{ticketId}/start")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<TicketResponse> startWorking(
            @PathVariable Long ticketId
    ) {
        return ResponseEntity.ok(service.startWorking(ticketId));
    }

    @PutMapping("/{ticketId}/hold")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<TicketResponse> hold(
            @PathVariable Long ticketId,
            @Valid @RequestBody HoldTicketRequest request
    ) {
        return ResponseEntity.ok(service.hold(ticketId, request));
    }

    @PutMapping("/{ticketId}/continue")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<TicketResponse> continueWorking(
            @PathVariable Long ticketId
    ) {
        return ResponseEntity.ok(service.continueWorking(ticketId));
    }

    @PutMapping("/{ticketId}/resolve")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<TicketResponse> resolve(
            @PathVariable Long ticketId,
            @Valid @RequestBody ResolveTicketRequest request
    ) {
        return ResponseEntity.ok(service.resolve(ticketId, request));
    }

    @PutMapping("/{ticketId}/cancel")
    @PreAuthorize("hasAnyRole('REQUESTER', 'SUPERVISOR')")
    public ResponseEntity<TicketResponse> cancel(
            @PathVariable Long ticketId,
            @Valid @RequestBody CancelTicketRequest request
    ) {
        return ResponseEntity.ok(service.cancel(ticketId, request));
    }

    @PutMapping("/{ticketId}/reopen")
    @PreAuthorize("hasRole('REQUESTER')")
    public ResponseEntity<TicketResponse> reopen(
            @PathVariable Long ticketId
    ) {
        return ResponseEntity.ok(service.reopen(ticketId));
    }

    @PutMapping("/{ticketId}/confirm-resolution")
    @PreAuthorize("hasRole('REQUESTER')")
    public ResponseEntity<TicketResponse> confirmResolution(
            @PathVariable Long ticketId
    ) {
        return ResponseEntity.ok(service.confirmResolution(ticketId));
    }
}
