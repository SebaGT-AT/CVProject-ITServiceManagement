package com.sebag.itsm.application.ticket;

import jakarta.validation.constraints.NotBlank;

public record AssignTicketRequest(
        @NotBlank String agentUsername
) {
}
