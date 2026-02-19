package org.slrparcelwebbe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StationMasterDashboardResponse {
    private String username;
    private String stationCode;
    private String stationName;
    private long totalParcels;
    private long todaysBookings;
    private long todaysDeliveries;
    private BigDecimal todaysRevenue;
} 