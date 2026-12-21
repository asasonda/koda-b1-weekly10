package com.koda.kodaweekly9.ticket.service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.category.models.Category;
import com.koda.kodaweekly9.category.repository.CategoryRepository;
import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.common.dto.PageResponse;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;
import com.koda.kodaweekly9.supportteammember.repository.SupportTeamMemberRepository;
import com.koda.kodaweekly9.ticket.dto.TicketDetailResponse;
import com.koda.kodaweekly9.ticket.dto.TicketListResponse;
import com.koda.kodaweekly9.ticket.dto.TicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketResponse;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.AssignTicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.CancelTicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.HoldTicketRequest;
import com.koda.kodaweekly9.ticket.dto.TicketStatusDto.ResolveTicketRequest;
import com.koda.kodaweekly9.ticket.dto.UpdateTicketRequest;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
import com.koda.kodaweekly9.ticket.exception.NotFoundTicketException;
import com.koda.kodaweekly9.ticket.models.Ticket;
import com.koda.kodaweekly9.ticket.models.TicketStatus;
import com.koda.kodaweekly9.ticket.repository.TicketRepository;
import com.koda.kodaweekly9.tickethistory.models.TicketHistoryAction;
import com.koda.kodaweekly9.tickethistory.service.TicketHistoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;
    private final AppUserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SupportTeamMemberRepository memberRepository;
    private final TicketHistoryService historyService;

    public TicketResponse findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public TicketResponse findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Invaid ID" + id);
        }
        Ticket ticket = repository.findById(id).orElseThrow(() -> new NotFoundTicketException(id));

        return TicketResponse.from(ticket);
    }

    @TrackExecutionTime
    @Transactional
    public TicketResponse create(TicketRequest request) {
        String userId = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        AppUser user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new NotFoundTicketException(Long.valueOf(userId)));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User tidak aktif");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category tidak ditemukan"));

        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category tidak aktif");
        }

        SupportTeam supportTeam = category.getSupportTeam();

        if (supportTeam == null || !Boolean.TRUE.equals(supportTeam.getIsActive())) {
            throw new InvalidRequestException("Support team tidak tersedia atau tidak aktif");
        }

        String ticketNumber = generateTicketNumber();

        Ticket ticket = new Ticket(
                ticketNumber,
                user,
                category,
                supportTeam,
                request.title(),
                request.description(),
                request.ticketType(),
                request.priority());

        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("ticketNumber", saved.getTicketNumber());
        newValues.put("status", saved.getStatus().name());
        newValues.put("assigneeId", null);
        newValues.put("categoryId", saved.getCategory().getId());

        historyService.record(
            saved,
            user,
            TicketHistoryAction.CREATE,
            null,
            newValues,
            "Ticket created"
        );

        return TicketResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<TicketListResponse> findAll(Pageable pageable) {
        var authentication = SecurityContextHolder
            .getContext()
            .getAuthentication();

        Long userId = Long.valueOf(authentication.getName());
        AppUser user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundTicketException(userId));

        List<String> roles = user.roleName();

        Page<TicketListResponse> result;

        if (roles.contains("ADMIN")) {
            result = repository.findAllProjected(pageable);
        }
        else if (roles.contains("SUPERVISOR")) {
            result = repository.findAllBySupervisor(userId, pageable);
        }
        else if (roles.contains("AGENT")) {
            result = repository.findAllByAssignee(userId, pageable);
        }
        else if (roles.contains("REQUESTER")) {
            result = repository.findAllByRequester(userId, pageable);
        }
        else{
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tidak memiliki akses melihat ticket");
        }

        return PageResponse.from(result);

    }

    @Transactional(readOnly = true)
    public TicketDetailResponse findById(Long ticketId) {
        var authentication = SecurityContextHolder.getContext()
            .getAuthentication();

        Long userId = Long.valueOf(authentication.getName());
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundTicketException(userId));

        List<String> roles = user.roleName();

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        validateAccess(ticket, userId, roles);
        return TicketDetailResponse.from(ticket);
    }

    @Transactional
    public TicketResponse update(Long ticketId, UpdateTicketRequest request) {

        var authentication = SecurityContextHolder.getContext()
            .getAuthentication();

        Long userId = Long.valueOf(authentication.getName());

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundTicketException(userId));

        List<String> roles = user.roleName();

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        validateAccess(ticket, userId, roles);

        if (!roles.contains("REQUESTER") || ticket.getRequester().getId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Hanya requester pemilik ticket yang dapat mengubah ticket");
        }

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new InvalidRequestException("Ticket hanya dapat diubah ketika status OPEN");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundTicketException(request.categoryId()));

        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new InvalidRequestException("Category tidak aktif");
        }

        SupportTeam supportTeam = category.getSupportTeam();

        if (supportTeam == null || !Boolean.TRUE.equals(supportTeam.getIsActive())) {
            throw new InvalidRequestException("Support team tidak tersedia atau tidak aktif");
        }

        if (ticket.getAssignee() != null && ticket.getSupportTeam().getId() != supportTeam.getId()) {
            throw new InvalidRequestException(
                    "Category tidak dapat dipindahkan ke support team lain setelah ticket di assign");
        }

        ticket.updateDetails(
                category,
                supportTeam,
                request.title(),
                request.description(),
                request.ticketType(),
                request.priority());

        return TicketResponse.from(ticket);
    }

    @Transactional
    public TicketResponse assign(Long ticketId, AssignTicketRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long supervisorId = Long.valueOf(authentication.getName());

        AppUser supervisor = userRepository.findById(supervisorId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Supervisor tidak ditemukan"
            ));

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new InvalidRequestException("Ticket hanya dapat di-assign ketika status OPEN");
        }

        AppUser assignee = userRepository.findById(request.assigneeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agent tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(assignee.getIsActive())) {
            throw new InvalidRequestException("Agent tidak aktif");
        }

        if (!assignee.roleName().contains("AGENT")) {
            throw new InvalidRequestException(
                    "User yang dipilih bukan Agent"
            );
        }

        boolean isMember = memberRepository
                .existsBySupportTeam_IdAndUser_IdAndIsActiveTrue(
                        ticket.getSupportTeam().getId(),
                        assignee.getId()
                );

        if (!isMember) {
            throw new InvalidRequestException("Agent bukan anggota aktif Support Team ticket ini");
        }

        Long oldAssigneeId = ticket.getAssignee() == null
            ? null
            : ticket.getAssignee().getId();

        ticket.assign(assignee);
        Ticket saved = repository.save(ticket);

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", saved.getStatus().name());
        oldValues.put("assigneeId", oldAssigneeId);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());
        newValues.put("assigneeId", assignee.getId());

        historyService.record(
                saved,
                supervisor,
                TicketHistoryAction.ASSIGN,
                oldValues,
                newValues,
                "Ticket assigned to " + assignee.getFullName()
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse startWorking(Long ticketId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long agentId = Long.valueOf(authentication.getName());

        AppUser agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agent tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(agent.getIsActive())
                || !agent.roleName().contains("AGENT")) {
            throw new InvalidRequestException(
                    "Hanya Agent aktif yang dapat memulai pekerjaan"
            );
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new InvalidRequestException("Ticket hanya dapat dimulai ketika status OPEN");
        }

        if (ticket.getAssignee() == null
                || ticket.getAssignee().getId() != agentId) {
            throw new InvalidRequestException(
                    "Ticket ini bukan ditugaskan kepada Anda"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());

        ticket.startWorking();
        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());

        historyService.record(
                saved,
                agent,
                TicketHistoryAction.START_WORKING,
                oldValues,
                newValues,
                "Agent started working on ticket"
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse hold(Long ticketId, HoldTicketRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long agentId = Long.valueOf(authentication.getName());

        AppUser agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agent tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(agent.getIsActive())
                || !agent.roleName().contains("AGENT")) {
            throw new InvalidRequestException(
                    "Hanya Agent aktif yang dapat melakukan Hold"
            );
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            throw new InvalidRequestException(
                    "Ticket hanya dapat di-Hold ketika status IN_PROGRESS"
            );
        }

        if (ticket.getAssignee() == null
                || ticket.getAssignee().getId() != agentId) {
            throw new InvalidRequestException(
                    "Ticket ini bukan ditugaskan kepada Anda"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());
        oldValues.put("pendingReason", ticket.getPendingReason());

        ticket.hold(request.pendingReason());

        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());
        newValues.put("pendingReason", saved.getPendingReason());

        historyService.record(
                saved,
                agent,
                TicketHistoryAction.HOLD,
                oldValues,
                newValues,
                "Ticket put on hold"
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse continueWorking(Long ticketId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long agentId = Long.valueOf(authentication.getName());

        AppUser agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agent tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(agent.getIsActive())
                || !agent.roleName().contains("AGENT")) {
            throw new InvalidRequestException(
                    "Hanya Agent aktif yang dapat melanjutkan pekerjaan"
            );
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new InvalidRequestException(
                    "Ticket hanya dapat dilanjutkan ketika status PENDING"
            );
        }

        if (ticket.getAssignee() == null
                || ticket.getAssignee().getId() != agentId) {
            throw new InvalidRequestException(
                    "Ticket ini bukan ditugaskan kepada Anda"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());
        oldValues.put("pendingReason", ticket.getPendingReason());

        ticket.continueWorking();

        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());
        newValues.put("pendingReason", saved.getPendingReason());

        historyService.record(
                saved,
                agent,
                TicketHistoryAction.CONTINUE_WORKING,
                oldValues,
                newValues,
                "Agent continued working on ticket"
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse resolve(Long ticketId, ResolveTicketRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long agentId = Long.valueOf(authentication.getName());

        AppUser agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agent tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(agent.getIsActive())
                || !agent.roleName().contains("AGENT")) {
            throw new InvalidRequestException(
                    "Hanya Agent aktif yang dapat menyelesaikan ticket"
            );
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            throw new InvalidRequestException(
                    "Ticket hanya dapat di-resolve ketika status IN_PROGRESS"
            );
        }

        if (ticket.getAssignee() == null
                || ticket.getAssignee().getId() != agentId) {
            throw new InvalidRequestException(
                    "Ticket ini bukan ditugaskan kepada Anda"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());
        oldValues.put("resolutionSummary", ticket.getResolutionSummary());

        ticket.resolve(request.resolutionSummary());
        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());
        newValues.put("resolutionSummary", saved.getResolutionSummary());

        historyService.record(
                saved,
                agent,
                TicketHistoryAction.RESOLVE,
                oldValues,
                newValues,
                "Agent resolved the ticket"
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse cancel(Long ticketId, CancelTicketRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = Long.valueOf(authentication.getName());

        AppUser actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(actor.getIsActive())) {
            throw new InvalidRequestException("User tidak aktif");
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        List<String> roles = actor.roleName();

        if (roles.contains("REQUESTER")) {
            if (ticket.getRequester().getId() != userId) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Hanya requester pemilik ticket yang dapat membatalkan"
                );
            }

            if (ticket.getStatus() != TicketStatus.OPEN) {
                throw new InvalidRequestException(
                        "Requester hanya dapat membatalkan ticket dengan status OPEN"
                );
            }

        } else if (roles.contains("SUPERVISOR")) {
            if (ticket.getStatus() != TicketStatus.OPEN
                    && ticket.getStatus() != TicketStatus.IN_PROGRESS) {
                throw new InvalidRequestException(
                        "Supervisor hanya dapat membatalkan ticket dengan status OPEN atau IN_PROGRESS"
                );
            }

            boolean isMember = memberRepository
                    .existsBySupportTeam_IdAndUser_IdAndIsActiveTrue(
                            ticket.getSupportTeam().getId(),
                            userId
                    );

            if (!isMember) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Supervisor bukan anggota aktif Support Team ticket ini"
                );
            }

        } else {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tidak memiliki akses untuk membatalkan ticket"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());
        oldValues.put("cancellationReason", ticket.getCancellationReason());

        ticket.cancel(request.cancellationReason());

        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());
        newValues.put("cancellationReason", saved.getCancellationReason());

        historyService.record(
                saved,
                actor,
                TicketHistoryAction.CANCEL,
                oldValues,
                newValues,
                "Ticket cancelled"
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse reopen(Long ticketId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long requesterId = Long.valueOf(authentication.getName());

        AppUser requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Requester tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(requester.getIsActive())) {
            throw new InvalidRequestException("Requester tidak aktif");
        }

        if (!requester.roleName().contains("REQUESTER")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Hanya Requester yang dapat reopen ticket"
            );
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getRequester().getId() != requesterId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Hanya pemilik ticket yang dapat reopen"
            );
        }

        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new InvalidRequestException(
                    "Ticket hanya dapat di-reopen ketika status RESOLVED"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());

        ticket.reopen();

        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());

        historyService.record(
                saved,
                requester,
                TicketHistoryAction.REOPEN,
                oldValues,
                newValues,
                "Requester reopened the ticket"
        );

        return TicketResponse.from(saved);
    }

    @Transactional
    public TicketResponse confirmResolution(Long ticketId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Long requesterId = Long.valueOf(authentication.getName());

        AppUser requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Requester tidak ditemukan"
                ));

        if (!Boolean.TRUE.equals(requester.getIsActive())) {
            throw new InvalidRequestException("Requester tidak aktif");
        }

        if (!requester.roleName().contains("REQUESTER")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Hanya Requester yang dapat mengonfirmasi resolution"
            );
        }

        Ticket ticket = repository.findWithDetailsById(ticketId)
                .orElseThrow(() -> new NotFoundTicketException(ticketId));

        if (ticket.getRequester().getId() != requesterId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Hanya pemilik ticket yang dapat mengonfirmasi resolution"
            );
        }

        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new InvalidRequestException(
                    "Ticket hanya dapat dikonfirmasi ketika status RESOLVED"
            );
        }

        Map<String, Object> oldValues = new HashMap<>();
        oldValues.put("status", ticket.getStatus().name());

        ticket.confirmResolution();

        Ticket saved = repository.save(ticket);

        Map<String, Object> newValues = new HashMap<>();
        newValues.put("status", saved.getStatus().name());

        historyService.record(
                saved,
                requester,
                TicketHistoryAction.CONFIRM_RESOLUTION,
                oldValues,
                newValues,
                "Requester confirmed ticket resolution"
        );

        return TicketResponse.from(saved);
    }

    private void validateAccess(Ticket ticket, Long userId, List<String> roles) {
        if (roles.contains("ADMIN")) {
            return;
        }
        if (roles.contains("REQUESTER") && ticket.getRequester().getId() == userId) {
            return;
        }
        if (roles.contains("AGENT") && ticket.getAssignee() != null && ticket.getAssignee().getId() == userId) {
            return;
        }
        if (roles.contains("SUPERVISOR")
                && memberRepository.existsBySupportTeam_IdAndUser_IdAndIsActiveTrue(ticket.getSupportTeam().getId(),
                        userId)) {

            return;
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tidak memiliki akses ke ticket ini");
    }

    private String generateTicketNumber() {
        String year = String.valueOf(OffsetDateTime.now().getYear());
        String uniqueCode = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
        return "TKT-%s-%s".formatted(year, uniqueCode);
    }
}
