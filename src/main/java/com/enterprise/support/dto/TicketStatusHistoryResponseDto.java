package com.enterprise.support.dto;

import com.enterprise.support.entity.TicketStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TicketStatusHistoryResponseDto {

    private Long id;
    private Long ticketId;
    private TicketStatus previousStatus;
    private TicketStatus newStatus;
    private Long changedById;
    private String changedByName;
    private LocalDateTime changedAt;
    private String note;
}
