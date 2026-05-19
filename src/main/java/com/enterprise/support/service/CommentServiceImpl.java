package com.enterprise.support.service;

import com.enterprise.support.dto.CommentRequestDto;
import com.enterprise.support.dto.CommentResponseDto;
import com.enterprise.support.entity.Comment;
import com.enterprise.support.entity.Ticket;
import com.enterprise.support.entity.User;
import com.enterprise.support.exception.ResourceNotFoundException;
import com.enterprise.support.mapper.CommentMapper;
import com.enterprise.support.repository.CommentRepository;
import com.enterprise.support.repository.TicketRepository;
import com.enterprise.support.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CommentResponseDto addComment(Long ticketId, CommentRequestDto requestDto) {
        Ticket ticket = findTicketById(ticketId);
        User author = userRepository.findById(requestDto.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Author user not found with id: " + requestDto.getAuthorId()
                ));

        Comment comment = Comment.builder()
                .ticket(ticket)
                .author(author)
                .content(requestDto.getContent())
                .build();

        return CommentMapper.toResponseDto(commentRepository.save(comment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDto> getCommentsByTicketId(Long ticketId) {
        findTicketById(ticketId);

        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(CommentMapper::toResponseDto)
                .toList();
    }

    private Ticket findTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
    }
}
