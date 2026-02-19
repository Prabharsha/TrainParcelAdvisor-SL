package org.slrparcelwebbe.models.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private long totalUsers;
    private long activeUsers;
    private long pendingUsers;
    private long disabledUsers;
    private long totalDestinations;
    private long activeDestinations;
    private long totalTrains;
    private long activeTrains;
} 