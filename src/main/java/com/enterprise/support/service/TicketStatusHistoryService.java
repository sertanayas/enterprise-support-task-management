package com.enterprise.support.service;

import com.enterprise.support.dto.TicketStatusHistoryResponseDto;
import java.util.List;

public interface TicketStatusHistoryService {

    List<TicketStatusHistoryResponseDto> getHistoryByTicketId(Long ticketId);
}
