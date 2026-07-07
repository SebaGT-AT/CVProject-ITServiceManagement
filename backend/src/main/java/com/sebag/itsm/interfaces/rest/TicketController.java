package com.sebag.itsm.interfaces.rest;

import com.sebag.itsm.application.auth.AuthService;
import com.sebag.itsm.application.ticket.AssignTicketRequest;
import com.sebag.itsm.application.ticket.CategoryResponse;
import com.sebag.itsm.application.ticket.CreateTicketRequest;
import com.sebag.itsm.application.ticket.PriorityPolicyResponse;
import com.sebag.itsm.application.ticket.TicketResponse;
import com.sebag.itsm.application.ticket.TicketService;
import com.sebag.itsm.application.ticket.UpdateTicketStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final AuthService authService;

    public TicketController(TicketService ticketService, AuthService authService) {
        this.ticketService = ticketService;
        this.authService = authService;
    }

    @Operation(summary = "Create a support ticket")
    @PostMapping
    public ResponseEntity<TicketResponse> create(
            @Valid @RequestBody CreateTicketRequest request,
            Authentication authentication
    ) {
        TicketResponse response = ticketService.create(request, authService.loadAuthenticatedUser(authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "List tickets visible to the authenticated user")
    @GetMapping
    public ResponseEntity<List<TicketResponse>> list(Authentication authentication) {
        List<TicketResponse> response = ticketService.listFor(authService.loadAuthenticatedUser(authentication.getName()));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get ticket details")
    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> getById(
            @PathVariable Long ticketId,
            Authentication authentication
    ) {
        TicketResponse response = ticketService.findById(ticketId, authService.loadAuthenticatedUser(authentication.getName()));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Assign a ticket to an agent")
    @PatchMapping("/{ticketId}/assignment")
    public ResponseEntity<TicketResponse> assign(
            @PathVariable Long ticketId,
            @Valid @RequestBody AssignTicketRequest request,
            Authentication authentication
    ) {
        TicketResponse response = ticketService.assign(ticketId, request, authService.loadAuthenticatedUser(authentication.getName()));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update ticket workflow status")
    @PatchMapping("/{ticketId}/status")
    public ResponseEntity<TicketResponse> updateStatus(
            @PathVariable Long ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest request,
            Authentication authentication
    ) {
        TicketResponse response = ticketService.updateStatus(ticketId, request, authService.loadAuthenticatedUser(authentication.getName()));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "List active ticket categories")
    @GetMapping("/catalog/categories")
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        return ResponseEntity.ok(ticketService.listCategories());
    }

    @Operation(summary = "List active priority policies")
    @GetMapping("/catalog/priorities")
    public ResponseEntity<List<PriorityPolicyResponse>> listPriorities() {
        return ResponseEntity.ok(ticketService.listPriorityPolicies());
    }
}
