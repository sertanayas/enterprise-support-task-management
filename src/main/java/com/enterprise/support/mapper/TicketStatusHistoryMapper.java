package com.enterprise.support.mapper;

import com.enterprise.support.dto.TicketStatusHistoryResponseDto;
import com.enterprise.support.entity.Ticket;
import com.enterprise.support.entity.TicketStatusHistory;
import com.enterprise.support.entity.User;

public final class TicketStatusHistoryMapper {

    private TicketStatusHistoryMapper() {
    }

    public static TicketStatusHistoryResponseDto toResponseDto(TicketStatusHistory history) {
        Ticket ticket = history.getTicket();
        User changedBy = history.getChangedBy();

        return TicketStatusHistoryResponseDto.builder()
                .id(history.getId())
                .ticketId(ticket != null ? ticket.getId() : null)
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .changedById(changedBy != null ? changedBy.getId() : null)
                .changedByName(changedBy != null ? changedBy.getFullName() : null)
                .changedAt(history.getChangedAt())
                .note(history.getNote())
                .build();
    }
}
