package com.enterprise.support.mapper;

import com.enterprise.support.dto.TicketResponseDto;
import com.enterprise.support.entity.Department;
import com.enterprise.support.entity.Ticket;
import com.enterprise.support.entity.User;

public final class TicketMapper {

    private TicketMapper() {
    }

    public static TicketResponseDto toResponseDto(Ticket ticket) {
        User createdBy = ticket.getCreatedBy();
        User assignedAgent = ticket.getAssignedAgent();
        Department department = ticket.getDepartment();

        return TicketResponseDto.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .createdById(createdBy != null ? createdBy.getId() : null)
                .createdByName(createdBy != null ? createdBy.getFullName() : null)
                .assignedToId(assignedAgent != null ? assignedAgent.getId() : null)
                .assignedToName(assignedAgent != null ? assignedAgent.getFullName() : null)
                .departmentId(department != null ? department.getId() : null)
                .departmentName(department != null ? department.getName() : null)
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .build();
    }
}
