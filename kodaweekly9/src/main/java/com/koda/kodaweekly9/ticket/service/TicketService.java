package com.koda.kodaweekly9.ticket.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.ticket.config.TicketProperties;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
import com.koda.kodaweekly9.ticket.exception.NotFoundException;
import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.ticket.models.TicketPage;
import com.koda.kodaweekly9.ticket.repository.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;
    private final TicketProperties properties;

    public Optional<Ticket> findByIdViaSelfInvocation(long id){
        return this.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Invaid ID" + id);
        }
        return repository.findById(id).or(() -> {
            throw new NotFoundException(id);
        });
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public List<Ticket> getAll() {
        return repository.findAll();
    }

    @TrackExecutionTime
    @Transactional
    public TicketPage findPage(long afterId, int size) {
        if (afterId < 0) {
            throw new InvalidRequestException("ID tidak boleh negative");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidRequestException("Page harus antara 1-100");
        }

        var pageable = PageRequest.of(0, size + 1);

        List<Ticket> results = repository.findByIdGreaterThanOrderByIdAsc(afterId, pageable);
        boolean hasMore = results.size() > size;
        List<Ticket> items = hasMore ? results.subList(0, size) : results;
        Long nextCursor = hasMore ? items.getLast().getId() : null;
        return new TicketPage(items, nextCursor);
    }

    
    // @TrackExecutionTime
    // public TicketResponse createTicket(TicketRequest request) {
    //     boolean duplicate = repository.getAll()
    //             .stream()
    //             .anyMatch(ticket -> ticket.reportNumber().equalsIgnoreCase(request.reportNumber()));

    //     if (duplicate) {
    //         throw new DuplicateException("ReportNumber already exists");
    //     }

    //     var ticket = new Ticket(
    //             0L,
    //             request.reportNumber(),
    //             request.title(),
    //             request.description(),
    //             request.reporter(),
    //             request.category(),
    //             request.priority(),
    //             TicketStatus.OPEN,
    //             OffsetDateTime.now());

    //     var create = repository.createTicket(ticket);
    //     return TicketResponse.from(create);
    // }

    // @TrackExecutionTime
    // public Optional<Ticket> update(long id, UpdateTicketRequest request) {
    //     if (id <= 0) {
    //         throw new InvalidRequestException("Ticket ID harus lebih dari 0");
    //     }

    //     if (request == null) {
    //         throw new InvalidRequestException("Update request is required");
    //     }

    //     Optional<Ticket> existing = repository.findById(id);

    //     if (existing.isEmpty()) {
    //         return Optional.empty();
    //     }

    //     Ticket current = existing.get();
    //     boolean duplicate = repository.getAll()
    //             .stream()
    //             .anyMatch(ticket ->
    //                     ticket.id() != id &&
    //                     ticket.reportNumber().equalsIgnoreCase(request.reportNumber()));

    //     if (duplicate) {
    //         throw new DuplicateException("Report number already exists");
    //     }

    //     Ticket replacement = new Ticket(
    //             id,
    //             request.reportNumber(),
    //             request.title(),
    //             request.description(),
    //             request.reporter(),
    //             request.category(),
    //             request.priority(),
    //             request.status(),
    //             current.createdAt()
    //     );
    //     return repository.update(replacement);
    // }

    // @TrackExecutionTime
    // public boolean deleteById(long id) {
    //     if (id <= 0) {
    //         throw new InvalidRequestException("Ticket ID <= 0");
    //     }
    //     Optional<Ticket> existing = repository.findById(id);
    //     if (existing.isEmpty()) {
    //         return false;
    //     }

    //     return repository.deleteById(id);
    // }
}
