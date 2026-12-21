package com.koda.kodaweekly9.ticket.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodaweekly9.ticket.dto.TicketListResponse;
import com.koda.kodaweekly9.ticket.models.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByIdGreaterThanOrderByIdAsc(Long afterId, Pageable pageable);

    @Query("""
        select new com.koda.kodaweekly9.ticket.dto.TicketListResponse(
            t.id,
            t.ticketNumber,
            t.title,
            t.requester.fullName,
            t.category.name,
            t.supportTeam.name,
            a.fullName,
            t.ticketType,
            t.priority,
            t.status
        )
        from Ticket t
        Left join t.assignee a
        where t.requester.id = :requesterId
        """)
    Page<TicketListResponse> findAllByRequester(@Param("requesterId") Long requesterId, Pageable pageable);

    @Query("""
        select new com.koda.kodaweekly9.ticket.dto.TicketListResponse(
            t.id,
            t.ticketNumber,
            t.title,
            t.requester.fullName,
            t.category.name,
            t.supportTeam.name,
            a.fullName,
            t.ticketType,
            t.priority,
            t.status
        )
        from Ticket t
        left join t.assignee a
        where t.assignee.id = :assigneeId
        """)
    Page<TicketListResponse> findAllByAssignee(@Param("assigneeId") Long assigneeId,Pageable pageable);

    @Query("""
        select new com.koda.kodaweekly9.ticket.dto.TicketListResponse(
            t.id,
            t.ticketNumber,
            t.title,
            t.requester.fullName,
            t.category.name,
            t.supportTeam.name,
            a.fullName,
            t.ticketType,
            t.priority,
            t.status
        )
        from Ticket t
        left join t.assignee a
        where t.supportTeam.id = :supportTeamId
        """)
    Page<TicketListResponse> findAllBySupportTeam(@Param("supportTeamId") Long supportTeamId,Pageable pageable);


    @Query("""
        SELECT new com.koda.kodaweekly9.ticket.dto.TicketListResponse(
            t.id,
            t.ticketNumber,
            t.title,
            t.requester.fullName,
            t.category.name,
            t.supportTeam.name,
            a.fullName,
            t.ticketType,
            t.priority,
            t.status
        )
        FROM Ticket t
        left join t.assignee a
        """)
    Page<TicketListResponse> findAllProjected(Pageable pageable);

    @Query("""
        select new com.koda.kodaweekly9.ticket.dto.TicketListResponse(
            t.id,
            t.ticketNumber,
            t.title,
            t.requester.fullName,
            t.category.name,
            t.supportTeam.name,
            a.fullName,
            t.ticketType,
            t.priority,
            t.status
        )
        from Ticket t
        left join t.assignee a
        where exists (
            select stm.id
            from SupportTeamMember stm
            where stm.supportTeam = t.supportTeam
            and stm.user.id = :userId
            and stm.isActive = true
        )
        """)
    Page<TicketListResponse> findAllBySupervisor(@Param("userId") Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {
        "requester",
        "category",
        "supportTeam",
        "assignee"
    })
    @Query("Select t from Ticket t where t.id = :id")
    Optional<Ticket> findWithDetailsById(@Param("id") Long id);
}
