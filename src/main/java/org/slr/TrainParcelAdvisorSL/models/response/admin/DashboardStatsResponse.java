package org.slr.TrainParcelAdvisorSL.models.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {
    private long totalUsers;
    private long activeUsers;
    private long totalParcels;
    private long totalStations;
    private long activeStations;
    private long totalTrains;
    private long activeTrains;
}
