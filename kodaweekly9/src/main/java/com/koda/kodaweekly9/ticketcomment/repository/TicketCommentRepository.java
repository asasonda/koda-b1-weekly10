package com.koda.kodaweekly9.ticketcomment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodaweekly9.ticketcomment.models.TicketComment;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {
    @EntityGraph(attributePaths = {"author"})
    @Query("""
        select tc
        from TicketComment tc
        where tc.ticket.id = :ticketId
        and (:includeInternal = true or tc.isInternal = false)
        order by tc.createdAt asc
        """)
    Page<TicketComment> findByTicket(
            @Param("ticketId") Long ticketId,
            @Param("includeInternal") boolean includeInternal,
            Pageable pageable
    );
}
