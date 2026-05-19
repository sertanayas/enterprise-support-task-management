package com.enterprise.support.service;

import com.enterprise.support.dto.TicketRequestDto;
import com.enterprise.support.dto.TicketResponseDto;
import com.enterprise.support.entity.Department;
import com.enterprise.support.entity.Ticket;
import com.enterprise.support.entity.TicketPriority;
import com.enterprise.support.entity.TicketStatus;
import com.enterprise.support.entity.TicketStatusHistory;
import com.enterprise.support.entity.User;
import com.enterprise.support.exception.ResourceNotFoundException;
import com.enterprise.support.mapper.TicketMapper;
import com.enterprise.support.repository.DepartmentRepository;
import com.enterprise.support.repository.TicketRepository;
import com.enterprise.support.repository.TicketStatusHistoryRepository;
import com.enterprise.support.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final TicketStatusHistoryRepository ticketStatusHistoryRepository;

    @Override
    @Transactional
    public TicketResponseDto createTicket(TicketRequestDto requestDto) {
        User createdBy = findUserById(requestDto.getCreatedById(), "Created by user");
        User assignedAgent = findOptionalUserById(requestDto.getAssignedToId(), "Assigned user");
        Department department = findOptionalDepartmentById(requestDto.getDepartmentId());

        Ticket ticket = Ticket.builder()
                .title(requestDto.getTitle())
                .description(requestDto.getDescription())
                .status(requestDto.getStatus() != null ? requestDto.getStatus() : TicketStatus.OPEN)
                .priority(requestDto.getPriority() != null ? requestDto.getPriority() : TicketPriority.MEDIUM)
                .createdBy(createdBy)
                .assignedAgent(assignedAgent)
                .department(department)
                .build();

        applyStatusTimestamps(ticket);

        return TicketMapper.toResponseDto(ticketRepository.save(ticket));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketResponseDto> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(TicketMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponseDto getTicketById(Long id) {
        return TicketMapper.toResponseDto(findTicketById(id));
    }

    @Override
    @Transactional
    public TicketResponseDto updateTicket(Long id, TicketRequestDto requestDto) {
        Ticket ticket = findTicketById(id);
        TicketStatus previousStatus = ticket.getStatus();
        TicketStatus newStatus = requestDto.getStatus() != null ? requestDto.getStatus() : ticket.getStatus();

        ticket.setTitle(requestDto.getTitle());
        ticket.setDescription(requestDto.getDescription());
        ticket.setStatus(newStatus);
        ticket.setPriority(requestDto.getPriority() != null ? requestDto.getPriority() : ticket.getPriority());
        ticket.setCreatedBy(findUserById(requestDto.getCreatedById(), "Created by user"));
        ticket.setAssignedAgent(findOptionalUserById(requestDto.getAssignedToId(), "Assigned user"));
        ticket.setDepartment(findOptionalDepartmentById(requestDto.getDepartmentId()));

        applyStatusTimestamps(ticket);
        Ticket savedTicket = ticketRepository.save(ticket);

        if (previousStatus != newStatus) {
            User changedBy = findUserById(resolveChangedById(requestDto), "Changed by user");
            ticketStatusHistoryRepository.save(TicketStatusHistory.builder()
                    .ticket(savedTicket)
                    .previousStatus(previousStatus)
                    .newStatus(newStatus)
                    .changedBy(changedBy)
                    .note(requestDto.getStatusChangeNote())
                    .build());
        }

        return TicketMapper.toResponseDto(savedTicket);
    }

    @Override
    @Transactional
    public void deleteTicket(Long id) {
        Ticket ticket = findTicketById(id);
        ticketRepository.delete(ticket);
    }

    private Ticket findTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
    }

    private User findUserById(Long id, String label) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(label + " not found with id: " + id));
    }

    private User findOptionalUserById(Long id, String label) {
        if (id == null) {
            return null;
        }
        return findUserById(id, label);
    }

    private Department findOptionalDepartmentById(Long id) {
        if (id == null) {
            return null;
        }
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private Long resolveChangedById(TicketRequestDto requestDto) {
        return requestDto.getChangedById() != null ? requestDto.getChangedById() : requestDto.getCreatedById();
    }

    private void applyStatusTimestamps(Ticket ticket) {
        if (ticket.getStatus() == TicketStatus.RESOLVED && ticket.getResolvedAt() == null) {
            ticket.setResolvedAt(LocalDateTime.now());
        }
        if (ticket.getStatus() == TicketStatus.CLOSED && ticket.getClosedAt() == null) {
            ticket.setClosedAt(LocalDateTime.now());
        }
    }
}
