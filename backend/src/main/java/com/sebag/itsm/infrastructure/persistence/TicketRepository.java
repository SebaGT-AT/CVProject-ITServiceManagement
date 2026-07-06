package com.sebag.itsm.infrastructure.persistence;

import com.sebag.itsm.domain.ticket.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByClientUsernameOrderByCreatedAtDesc(String username);
}
