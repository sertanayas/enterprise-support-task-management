package com.enterprise.support.service;

import com.enterprise.support.dto.TicketRequestDto;
import com.enterprise.support.dto.TicketResponseDto;
import java.util.List;

public interface TicketService {

    TicketResponseDto createTicket(TicketRequestDto requestDto);

    List<TicketResponseDto> getAllTickets();

    TicketResponseDto getTicketById(Long id);

    TicketResponseDto updateTicket(Long id, TicketRequestDto requestDto);

    void deleteTicket(Long id);
}
