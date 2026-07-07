package com.sebag.itsm.infrastructure.persistence;

import com.sebag.itsm.domain.ticket.PriorityPolicy;
import com.sebag.itsm.domain.ticket.TicketPriority;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriorityPolicyRepository extends JpaRepository<PriorityPolicy, Long> {

    Optional<PriorityPolicy> findByCode(TicketPriority code);

    List<PriorityPolicy> findByActiveTrueOrderByResolutionTargetHoursAsc();
}
