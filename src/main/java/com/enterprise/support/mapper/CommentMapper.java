package com.enterprise.support.mapper;

import com.enterprise.support.dto.CommentResponseDto;
import com.enterprise.support.entity.Comment;
import com.enterprise.support.entity.Ticket;
import com.enterprise.support.entity.User;

public final class CommentMapper {

    private CommentMapper() {
    }

    public static CommentResponseDto toResponseDto(Comment comment) {
        Ticket ticket = comment.getTicket();
        User author = comment.getAuthor();

        return CommentResponseDto.builder()
                .id(comment.getId())
                .ticketId(ticket != null ? ticket.getId() : null)
                .authorId(author != null ? author.getId() : null)
                .authorName(author != null ? author.getFullName() : null)
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
