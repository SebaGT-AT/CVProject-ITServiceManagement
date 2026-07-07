package com.sebag.itsm.domain.ticket;

import com.sebag.itsm.domain.auth.UserAccount;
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
import java.time.OffsetDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "priority_policy_id", nullable = false)
    private PriorityPolicy priorityPolicy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TicketStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private UserAccount client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private UserAccount assignedAgent;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime dueAt;

    private OffsetDateTime resolvedAt;

    protected Ticket() {
    }

    public Ticket(
            String code,
            String title,
            String description,
            Category category,
            PriorityPolicy priorityPolicy,
            TicketStatus status,
            UserAccount client,
            UserAccount assignedAgent,
            OffsetDateTime createdAt,
            OffsetDateTime dueAt
    ) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priorityPolicy = priorityPolicy;
        this.status = status;
        this.client = client;
        this.assignedAgent = assignedAgent;
        this.createdAt = createdAt;
        this.dueAt = dueAt;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public PriorityPolicy getPriorityPolicy() {
        return priorityPolicy;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public UserAccount getClient() {
        return client;
    }

    public UserAccount getAssignedAgent() {
        return assignedAgent;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getDueAt() {
        return dueAt;
    }

    public OffsetDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void assignAgent(UserAccount assignedAgent) {
        this.assignedAgent = assignedAgent;
        if (status == TicketStatus.NEW) {
            this.status = TicketStatus.ASSIGNED;
        }
    }

    public void changeStatus(TicketStatus status) {
        this.status = status;
        if (status == TicketStatus.RESOLVED) {
            this.resolvedAt = OffsetDateTime.now();
            return;
        }

        if (status != TicketStatus.CLOSED) {
            this.resolvedAt = null;
        }
    }
}
