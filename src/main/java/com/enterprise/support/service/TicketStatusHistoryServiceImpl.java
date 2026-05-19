package com.enterprise.support.service;

import com.enterprise.support.dto.TicketStatusHistoryResponseDto;
import com.enterprise.support.exception.ResourceNotFoundException;
import com.enterprise.support.mapper.TicketStatusHistoryMapper;
import com.enterprise.support.repository.TicketRepository;
import com.enterprise.support.repository.TicketStatusHistoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketStatusHistoryServiceImpl implements TicketStatusHistoryService {

    private final TicketStatusHistoryRepository ticketStatusHistoryRepository;
    private final TicketRepository ticketRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TicketStatusHistoryResponseDto> getHistoryByTicketId(Long ticketId) {
        if (!ticketRepository.existsById(ticketId)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + ticketId);
        }

        return ticketStatusHistoryRepository.findByTicketIdOrderByChangedAtAsc(ticketId).stream()
                .map(TicketStatusHistoryMapper::toResponseDto)
                .toList();
    }
}
