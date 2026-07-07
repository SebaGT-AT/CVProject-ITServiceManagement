package com.sebag.itsm.application.ticket;

import com.sebag.itsm.application.auth.AuthenticatedUser;
import com.sebag.itsm.domain.auth.RoleName;
import com.sebag.itsm.domain.auth.UserAccount;
import com.sebag.itsm.domain.shared.AccessDeniedException;
import com.sebag.itsm.domain.shared.BusinessRuleException;
import com.sebag.itsm.domain.shared.ResourceNotFoundException;
import com.sebag.itsm.domain.ticket.Category;
import com.sebag.itsm.domain.ticket.PriorityPolicy;
import com.sebag.itsm.domain.ticket.Ticket;
import com.sebag.itsm.domain.ticket.TicketStatus;
import com.sebag.itsm.infrastructure.persistence.CategoryRepository;
import com.sebag.itsm.infrastructure.persistence.PriorityPolicyRepository;
import com.sebag.itsm.infrastructure.persistence.TicketRepository;
import com.sebag.itsm.infrastructure.persistence.UserAccountRepository;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserAccountRepository userAccountRepository;
    private final CategoryRepository categoryRepository;
    private final PriorityPolicyRepository priorityPolicyRepository;
    private final AtomicLong sequence = new AtomicLong(1000L);
    private final Map<TicketStatus, EnumSet<TicketStatus>> allowedTransitions = Map.of(
            TicketStatus.NEW, EnumSet.of(TicketStatus.ASSIGNED, TicketStatus.CANCELED),
            TicketStatus.ASSIGNED, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.PENDING_CUSTOMER, TicketStatus.PENDING_THIRD_PARTY, TicketStatus.CANCELED),
            TicketStatus.IN_PROGRESS, EnumSet.of(TicketStatus.PENDING_CUSTOMER, TicketStatus.PENDING_THIRD_PARTY, TicketStatus.RESOLVED, TicketStatus.CANCELED),
            TicketStatus.PENDING_CUSTOMER, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CANCELED),
            TicketStatus.PENDING_THIRD_PARTY, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CANCELED),
            TicketStatus.RESOLVED, EnumSet.of(TicketStatus.CLOSED, TicketStatus.IN_PROGRESS),
            TicketStatus.CLOSED, EnumSet.noneOf(TicketStatus.class),
            TicketStatus.CANCELED, EnumSet.noneOf(TicketStatus.class)
    );

    public TicketService(
            TicketRepository ticketRepository,
            UserAccountRepository userAccountRepository,
            CategoryRepository categoryRepository,
            PriorityPolicyRepository priorityPolicyRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.userAccountRepository = userAccountRepository;
        this.categoryRepository = categoryRepository;
        this.priorityPolicyRepository = priorityPolicyRepository;
    }

    @Transactional
    public TicketResponse create(CreateTicketRequest request, AuthenticatedUser authenticatedUser) {
        UserAccount client = userAccountRepository.findById(authenticatedUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated client not found"));
        Category category = categoryRepository.findByNameIgnoreCase(request.categoryName())
                .filter(Category::isActive)
                .orElseThrow(() -> new BusinessRuleException("Category is not available"));
        PriorityPolicy priorityPolicy = priorityPolicyRepository.findByCode(request.priority())
                .filter(PriorityPolicy::isActive)
                .orElseThrow(() -> new BusinessRuleException("Priority policy is not available"));

        OffsetDateTime createdAt = OffsetDateTime.now();
        Ticket ticket = new Ticket(
                generateCode(),
                request.title(),
                request.description(),
                category,
                priorityPolicy,
                TicketStatus.NEW,
                client,
                null,
                createdAt,
                createdAt.plusHours(priorityPolicy.getResolutionTargetHours())
        );

        return toResponse(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listFor(AuthenticatedUser authenticatedUser) {
        if (authenticatedUser.hasRole(RoleName.ROLE_ADMIN.name()) || authenticatedUser.hasRole(RoleName.ROLE_AGENT.name())) {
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

        if (authenticatedUser.hasRole(RoleName.ROLE_ADMIN.name()) || authenticatedUser.hasRole(RoleName.ROLE_AGENT.name())) {
            return toResponse(ticket);
        }

        if (!ticket.getClient().getUsername().equals(authenticatedUser.username())) {
            throw new AccessDeniedException("You do not have access to this ticket");
        }

        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse assign(Long ticketId, AssignTicketRequest request, AuthenticatedUser authenticatedUser) {
        if (!authenticatedUser.hasRole(RoleName.ROLE_ADMIN.name())) {
            throw new AccessDeniedException("Only admins can assign tickets");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        UserAccount agent = userAccountRepository.findByUsername(request.agentUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        boolean isAgent = agent.getRoles().stream().anyMatch(role -> role.getName() == RoleName.ROLE_AGENT);
        if (!isAgent) {
            throw new BusinessRuleException("Selected user is not an agent");
        }

        ticket.assignAgent(agent);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse updateStatus(Long ticketId, UpdateTicketStatusRequest request, AuthenticatedUser authenticatedUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        validateStatusChange(ticket, request.status(), authenticatedUser);
        ticket.changeStatus(request.status());
        return toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName(), category.getDescription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PriorityPolicyResponse> listPriorityPolicies() {
        return priorityPolicyRepository.findByActiveTrueOrderByResolutionTargetHoursAsc().stream()
                .map(policy -> new PriorityPolicyResponse(
                        policy.getCode().name(),
                        policy.getResponseTargetHours(),
                        policy.getResolutionTargetHours()
                ))
                .toList();
    }

    private String generateCode() {
        return "INC-" + System.currentTimeMillis() + "-" + sequence.incrementAndGet();
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getCode(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory().getName(),
                ticket.getPriorityPolicy().getCode(),
                ticket.getStatus(),
                ticket.getClient().getUsername(),
                ticket.getAssignedAgent() == null ? null : ticket.getAssignedAgent().getUsername(),
                ticket.getPriorityPolicy().getResponseTargetHours(),
                ticket.getPriorityPolicy().getResolutionTargetHours(),
                ticket.getCreatedAt(),
                ticket.getDueAt(),
                ticket.getResolvedAt()
        );
    }

    private void validateStatusChange(Ticket ticket, TicketStatus targetStatus, AuthenticatedUser authenticatedUser) {
        if (authenticatedUser.hasRole(RoleName.ROLE_CLIENT.name())) {
            validateClientStatusChange(ticket, targetStatus, authenticatedUser);
            return;
        }

        if (authenticatedUser.hasRole(RoleName.ROLE_AGENT.name())
                && ticket.getAssignedAgent() != null
                && !ticket.getAssignedAgent().getUsername().equals(authenticatedUser.username())) {
            throw new AccessDeniedException("Agents can only change their assigned tickets");
        }

        if ((targetStatus == TicketStatus.ASSIGNED || targetStatus == TicketStatus.IN_PROGRESS) && ticket.getAssignedAgent() == null) {
            throw new BusinessRuleException("Ticket must have an assigned agent before moving to this status");
        }

        ensureTransitionAllowed(ticket.getStatus(), targetStatus);
    }

    private void validateClientStatusChange(Ticket ticket, TicketStatus targetStatus, AuthenticatedUser authenticatedUser) {
        if (!ticket.getClient().getUsername().equals(authenticatedUser.username())) {
            throw new AccessDeniedException("You do not have access to this ticket");
        }

        if (ticket.getStatus() != TicketStatus.RESOLVED || targetStatus != TicketStatus.CLOSED) {
            throw new AccessDeniedException("Clients can only close resolved tickets");
        }
    }

    private void ensureTransitionAllowed(TicketStatus currentStatus, TicketStatus targetStatus) {
        if (currentStatus == targetStatus) {
            throw new BusinessRuleException("Ticket is already in the requested status");
        }

        EnumSet<TicketStatus> allowedTargets = allowedTransitions.getOrDefault(currentStatus, EnumSet.noneOf(TicketStatus.class));
        if (!allowedTargets.contains(targetStatus)) {
            throw new BusinessRuleException("Transition from " + currentStatus + " to " + targetStatus + " is not allowed");
        }
    }
}
