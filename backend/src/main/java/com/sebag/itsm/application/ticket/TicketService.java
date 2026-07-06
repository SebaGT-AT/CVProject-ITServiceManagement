package com.sebag.itsm.application.ticket;

import com.sebag.itsm.application.auth.AuthenticatedUser;
import com.sebag.itsm.domain.auth.UserAccount;
import com.sebag.itsm.domain.shared.AccessDeniedException;
import com.sebag.itsm.domain.shared.ResourceNotFoundException;
import com.sebag.itsm.domain.ticket.Ticket;
import com.sebag.itsm.domain.ticket.TicketPriority;
import com.sebag.itsm.domain.ticket.TicketStatus;
import com.sebag.itsm.infrastructure.persistence.TicketRepository;
import com.sebag.itsm.infrastructure.persistence.UserAccountRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserAccountRepository userAccountRepository;
    private final AtomicLong sequence = new AtomicLong(1000L);

    public TicketService(TicketRepository ticketRepository, UserAccountRepository userAccountRepository) {
        this.ticketRepository = ticketRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public TicketResponse create(CreateTicketRequest request, AuthenticatedUser authenticatedUser) {
        UserAccount client = userAccountRepository.findById(authenticatedUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated client not found"));

        OffsetDateTime createdAt = OffsetDateTime.now();
        Ticket ticket = new Ticket(
                generateCode(),
                request.title(),
                request.description(),
                request.category(),
                request.priority(),
                TicketStatus.NEW,
                client,
                null,
                createdAt,
                createdAt.plusHours(resolveHours(request.priority()))
        );

        return toResponse(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listFor(AuthenticatedUser authenticatedUser) {
        if (authenticatedUser.hasRole("ROLE_ADMIN") || authenticatedUser.hasRole("ROLE_AGENT")) {
            return ticketRepository.findAll().stream()
                    .map(this::toResponse)
                    .toList();
        }

        return ticketRepository.findByClientUsernameOrderByCreatedAtDesc(authenticatedUser.username()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse findById(Long ticketId, AuthenticatedUser authenticatedUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        if (authenticatedUser.hasRole("ROLE_ADMIN") || authenticatedUser.hasRole("ROLE_AGENT")) {
            return toResponse(ticket);
        }

        if (!ticket.getClient().getUsername().equals(authenticatedUser.username())) {
            throw new AccessDeniedException("You do not have access to this ticket");
        }

        return toResponse(ticket);
    }

    private String generateCode() {
        return "INC-" + System.currentTimeMillis() + "-" + sequence.incrementAndGet();
    }

    private long resolveHours(TicketPriority priority) {
        return switch (priority) {
            case LOW -> 72L;
            case MEDIUM -> 24L;
            case HIGH -> 8L;
            case CRITICAL -> 4L;
        };
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getCode(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getClient().getUsername(),
                ticket.getAssignedAgent() == null ? null : ticket.getAssignedAgent().getUsername(),
                ticket.getCreatedAt(),
                ticket.getDueAt(),
                ticket.getResolvedAt()
        );
    }
}
