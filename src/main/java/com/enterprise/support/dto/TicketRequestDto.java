package com.enterprise.support.dto;

import com.enterprise.support.entity.TicketPriority;
import com.enterprise.support.entity.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketRequestDto {

    @NotBlank(message = "Title is required")
    @Size(max = 180, message = "Title must be at most 180 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    private TicketStatus status;

    private TicketPriority priority;

    @NotNull(message = "Created by user ID is required")
    private Long createdById;

    private Long assignedToId;

    private Long departmentId;

    private Long changedById;

    @Size(max = 500, message = "Status change note must be at most 500 characters")
    private String statusChangeNote;
}
