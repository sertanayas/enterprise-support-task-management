package com.enterprise.support.controller;

import com.enterprise.support.dto.TicketStatusHistoryResponseDto;
import com.enterprise.support.service.TicketStatusHistoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/{ticketId}/history")
@RequiredArgsConstructor
public class TicketStatusHistoryController {

    private final TicketStatusHistoryService ticketStatusHistoryService;

    @GetMapping
    public ResponseEntity<List<TicketStatusHistoryResponseDto>> getHistoryByTicketId(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketStatusHistoryService.getHistoryByTicketId(ticketId));
    }
}
