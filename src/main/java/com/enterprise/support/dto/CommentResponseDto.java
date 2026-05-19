package com.enterprise.support.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CommentResponseDto {

    private Long id;
    private Long ticketId;
    private Long authorId;
    private String authorName;
    private String content;
    private LocalDateTime createdAt;
}
