package com.enterprise.support.repository;

import com.enterprise.support.entity.Ticket;
import com.enterprise.support.entity.TicketPriority;
import com.enterprise.support.entity.TicketStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByCreatedById(Long createdById);

    List<Ticket> findByAssignedAgentId(Long assignedAgentId);

    List<Ticket> findByDepartmentId(Long departmentId);

    long countByStatus(TicketStatus status);

    long countByPriority(TicketPriority priority);
}
