package com.enterprise.support.service;

import com.enterprise.support.dto.DashboardSummaryDto;
import com.enterprise.support.entity.TicketPriority;
import com.enterprise.support.entity.TicketStatus;
import com.enterprise.support.repository.CommentRepository;
import com.enterprise.support.repository.DepartmentRepository;
import com.enterprise.support.repository.TicketRepository;
import com.enterprise.support.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        return DashboardSummaryDto.builder()
                .totalTickets(ticketRepository.count())
                .openTickets(ticketRepository.countByStatus(TicketStatus.OPEN))
                .inProgressTickets(ticketRepository.countByStatus(TicketStatus.IN_PROGRESS))
                .resolvedTickets(ticketRepository.countByStatus(TicketStatus.RESOLVED))
                .closedTickets(ticketRepository.countByStatus(TicketStatus.CLOSED))
                .highPriorityTickets(ticketRepository.countByPriority(TicketPriority.HIGH))
                .urgentPriorityTickets(ticketRepository.countByPriority(TicketPriority.URGENT))
                .totalComments(commentRepository.count())
                .totalDepartments(departmentRepository.count())
                .totalUsers(userRepository.count())
                .build();
    }
}
