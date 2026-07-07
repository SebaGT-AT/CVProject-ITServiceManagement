package com.sebag.itsm.application.ticket;

import com.sebag.itsm.domain.ticket.TicketPriority;
import com.sebag.itsm.domain.ticket.TicketStatus;
import java.time.OffsetDateTime;

public record TicketResponse(
        Long id,
        String code,
        String title,
        String description,
        String categoryName,
        TicketPriority priority,
        TicketStatus status,
        String clientUsername,
        String assignedAgentUsername,
        long responseTargetHours,
        long resolutionTargetHours,
        OffsetDateTime createdAt,
        OffsetDateTime dueAt,
        OffsetDateTime resolvedAt
) {
}
