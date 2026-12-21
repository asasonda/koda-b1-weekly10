package com.koda.kodaweekly9.tickethistory.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.tickethistory.models.TicketHistory;
import com.koda.kodaweekly9.tickethistory.models.TicketHistoryAction;
import com.koda.kodaweekly9.tickethistory.repository.TicketHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {
    private final TicketHistoryRepository repository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(
            Ticket ticket,
            AppUser actor,
            TicketHistoryAction action,
            Map<String, Object> oldValues,
            Map<String, Object> newValues,
            String description
    ) {
        TicketHistory history = new TicketHistory(
                ticket,
                actor,
                action,
                oldValues,
                newValues,
                description
        );

        repository.save(history);
    }
}
