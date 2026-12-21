package com.koda.kodaweekly9.ticket.models;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.category.models.Category;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "tickets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "ticket_number", nullable = false, length = 100, unique = true)
    private String ticketNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private AppUser requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "support_team_id", nullable = false)
    private SupportTeam supportTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id", nullable = true)
    private AppUser assignee;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false)
    private TicketType ticketType;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TicketStatus status;

    @Column(name = "pending_reason", columnDefinition = "TEXT")
    private String pendingReason;

    @Column(name = "resolution_summary", columnDefinition = "TEXT")
    private String resolutionSummary;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "assigned_at")
    private OffsetDateTime assignedAt;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "resolved_at")
    private OffsetDateTime resolvedAt;

    @Column(name = "closed_at")
    private OffsetDateTime closedAt;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public Ticket(String ticketNumber, AppUser requester, Category category, SupportTeam supportTeam, String title, String description, TicketType ticketType, TicketPriority priority
    ) {
        this.ticketNumber = ticketNumber;
        this.requester = requester;
        this.category = category;
        this.supportTeam = supportTeam;
        this.title = title;
        this.description = description;
        this.ticketType = ticketType;
        this.priority = priority;
        this.status = TicketStatus.OPEN;
        this.assignee = null;
        this.version = 0;
        this.createdAt = OffsetDateTime.now();
    }

    public void updateDetails(
        Category category,
        SupportTeam supportTeam,
        String title,
        String description,
        TicketType ticketType,
        TicketPriority priority) {

        this.category = category;
        this.supportTeam = supportTeam;
        this.title = title;
        this.description = description;
        this.ticketType = ticketType;
        this.priority = priority;
        this.updatedAt = OffsetDateTime.now();
    }

    public void assign(AppUser assignee) {
        this.assignee = assignee;
        this.assignedAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }
    public void startWorking() {
        this.status = TicketStatus.IN_PROGRESS;
        this.startedAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    public void hold(String pendingReason) {
        this.status = TicketStatus.PENDING;
        this.pendingReason = pendingReason;
        this.updatedAt = OffsetDateTime.now();
    }

    public void continueWorking() {
        this.status = TicketStatus.IN_PROGRESS;
        this.pendingReason = null;
        this.updatedAt = OffsetDateTime.now();
    }

    public void resolve(String resolutionSummary) {
        this.status = TicketStatus.RESOLVED;
        this.resolutionSummary = resolutionSummary;
        this.resolvedAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    public void cancel(String cancellationReason) {
        this.status = TicketStatus.CANCELED;
        this.cancellationReason = cancellationReason;
        this.cancelledAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    public void reopen() {
        this.status = TicketStatus.IN_PROGRESS;
        this.updatedAt = OffsetDateTime.now();
    }

    public void confirmResolution() {
        this.status = TicketStatus.CLOSED;
        this.closedAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }
}
