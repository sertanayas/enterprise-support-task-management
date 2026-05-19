package com.enterprise.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequestDto {

    @NotNull(message = "Author user ID is required")
    private Long authorId;

    @NotBlank(message = "Comment content is required")
    @Size(max = 5000, message = "Comment content must be at most 5000 characters")
    private String content;
}
