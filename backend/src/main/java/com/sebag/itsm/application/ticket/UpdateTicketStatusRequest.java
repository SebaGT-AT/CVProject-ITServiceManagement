package com.sebag.itsm.application.ticket;

import com.sebag.itsm.domain.ticket.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(
        @NotNull TicketStatus status
) {
}
