package com.sebag.itsm.application.ticket;

import com.sebag.itsm.domain.ticket.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank @Size(max = 140) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotBlank @Size(max = 80) String categoryName,
        @NotNull TicketPriority priority
) {
}
