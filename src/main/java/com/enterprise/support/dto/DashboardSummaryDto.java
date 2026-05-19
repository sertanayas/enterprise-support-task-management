package com.enterprise.support.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DashboardSummaryDto {

    private long totalTickets;
    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long closedTickets;
    private long highPriorityTickets;
    private long urgentPriorityTickets;
    private long totalComments;
    private long totalDepartments;
    private long totalUsers;
}
