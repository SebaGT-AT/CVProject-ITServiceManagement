package com.sebag.itsm.domain.ticket;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "priority_policies")
public class PriorityPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 32)
    private TicketPriority code;

    @Column(nullable = false)
    private long responseTargetHours;

    @Column(nullable = false)
    private long resolutionTargetHours;

    @Column(nullable = false)
    private boolean active;

    protected PriorityPolicy() {
    }

    public PriorityPolicy(
            TicketPriority code,
            long responseTargetHours,
            long resolutionTargetHours,
            boolean active
    ) {
        this.code = code;
        this.responseTargetHours = responseTargetHours;
        this.resolutionTargetHours = resolutionTargetHours;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public TicketPriority getCode() {
        return code;
    }

    public long getResponseTargetHours() {
        return responseTargetHours;
    }

    public long getResolutionTargetHours() {
        return resolutionTargetHours;
    }

    public boolean isActive() {
        return active;
    }
}
