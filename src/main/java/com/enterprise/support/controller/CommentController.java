package com.enterprise.support.controller;

import com.enterprise.support.dto.CommentRequestDto;
import com.enterprise.support.dto.CommentResponseDto;
import com.enterprise.support.service.CommentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponseDto> addComment(
            @PathVariable Long ticketId,
            @Valid @RequestBody CommentRequestDto requestDto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(ticketId, requestDto));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponseDto>> getCommentsByTicketId(@PathVariable Long ticketId) {
        return ResponseEntity.ok(commentService.getCommentsByTicketId(ticketId));
    }
}
