package com.enterprise.support.service;

import com.enterprise.support.dto.CommentRequestDto;
import com.enterprise.support.dto.CommentResponseDto;
import java.util.List;

public interface CommentService {

    CommentResponseDto addComment(Long ticketId, CommentRequestDto requestDto);

    List<CommentResponseDto> getCommentsByTicketId(Long ticketId);
}
