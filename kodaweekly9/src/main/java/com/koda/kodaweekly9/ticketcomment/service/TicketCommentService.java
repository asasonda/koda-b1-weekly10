package com.koda.kodaweekly9.ticketcomment.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.supportteammember.repository.SupportTeamMemberRepository;
import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.ticket.repository.TicketRepository;
import com.koda.kodaweekly9.ticketcomment.dto.TicketCommentRequest;
import com.koda.kodaweekly9.ticketcomment.dto.TicketCommentResponse;
import com.koda.kodaweekly9.ticketcomment.models.TicketComment;
import com.koda.kodaweekly9.ticketcomment.repository.TicketCommentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketCommentService {
    private final TicketCommentRepository repository;
    private final TicketRepository ticketRepository;
    private final AppUserRepository userRepository;
    private final SupportTeamMemberRepository memberRepository;

    @Transactional
    public TicketCommentResponse create(
            Long ticketId,
            TicketCommentRequest request
    ) {
        Long userId = getCurrentUserId();

        AppUser author = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User tidak ditemukan"
                ));

        validateActiveUser(author);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket tidak ditemukan"
                ));

        List<String> roles = author.roleName();

        validateTicketAccess(ticket, userId, roles);

        if (!StringUtils.hasText(request.content())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Komentar tidak boleh kosong"
            );
        }

        if (request.isInternal()
                && !canAccessInternal(ticket, userId, roles)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tidak memiliki izin membuat internal note"
            );
        }

        TicketComment comment = new TicketComment(
                ticket,
                author,
                request.content(),
                request.isInternal()
        );

        TicketComment savedComment = repository.save(comment);

        return TicketCommentResponse.from(savedComment);
    }

    @Transactional(readOnly = true)
    public Page<TicketCommentResponse> findAll(
            Long ticketId,
            Pageable pageable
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

        boolean includeInternal =
                canAccessInternal(ticket, userId, roles);

        return repository.findByTicket(
                ticketId,
                includeInternal,
                pageable
        ).map(TicketCommentResponse::from);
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
                && ticket.getRequester().getId() == userId) {
            return;
        }

        if (roles.contains("AGENT")
                && ticket.getAssignee() != null
                && ticket.getAssignee().getId() == userId) {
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
                    && ticket.getAssignee().getId() == userId;
        }

        if (roles.contains("SUPERVISOR")) {
            return memberRepository.existsBySupportTeam_IdAndUser_IdAndIsActiveTrue(
                    ticket.getSupportTeam().getId(),
                    userId
            );
        }

        return false;
    }
}
