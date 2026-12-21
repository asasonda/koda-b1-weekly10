package com.koda.kodaweekly9.tickethistory.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaweekly9.tickethistory.models.TicketHistory;

public interface  TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    @EntityGraph(attributePaths = {"actor"})
    Page<TicketHistory> findByTicket_IdOrderByCreatedAtDesc(Long ticketId,Pageable pageable);
}
