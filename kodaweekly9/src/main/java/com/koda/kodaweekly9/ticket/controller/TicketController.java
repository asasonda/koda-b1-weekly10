package com.koda.kodaweekly9.ticket.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaweekly9.ticket.dto.TicketPageResponse;
import com.koda.kodaweekly9.ticket.dto.TicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketResponse;
import com.koda.kodaweekly9.ticket.dto.UpdateTicketRequest;
import com.koda.kodaweekly9.ticket.service.TicketService;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;



@Tag(name = "Ticket", description = "Ticket Management Api")
@RestController
@RequestMapping("/api/v1/ticket")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = Objects.requireNonNull(service);
    }

    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ticket ditemukan"),
        @ApiResponse(responseCode = "400", description = "Invalid Ticket ID", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "404", description = "Ticket not found", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),

    })

    @GetMapping
    public ResponseEntity<List<TicketResponse>> getAll() {
        List<TicketResponse> responses = service.getAll().stream().map(TicketResponse::from).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> findById(@PathVariable("id") long id) {
        return ResponseEntity.of(service.findById(id).map(TicketResponse::from));
    }

    @GetMapping("/pagination")
    public ResponseEntity<TicketPageResponse> findPage(
        @RequestParam(name = "afterId", defaultValue = "0") @PositiveOrZero long afterId,
        @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        var page = service.findPage(afterId, size);
        var response = TicketPageResponse.from(page);
        return ResponseEntity.ok(response);
    }

    // @PostMapping
    // public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody TicketRequest request) {
    //     var response = service.createTicket(request);

    //     return ResponseEntity.status(HttpStatus.CREATED).body(response);
    // }

    // @PutMapping("/{id}")
    // public ResponseEntity<TicketResponse> update(
    //     @PathVariable("id") 
    //     @Positive long id, 
    //     @Valid @RequestBody UpdateTicketRequest request
    // ) {
    //     return ResponseEntity.of(service.update(id,request).map(TicketResponse::from));
    // }
    
    // @DeleteMapping("/{id}")
    // public ResponseEntity<Void> delete(@PathVariable("id") @Positive long id){
    //     boolean deleted = service.deleteById(id);
    //     return  deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    // }
    
}
