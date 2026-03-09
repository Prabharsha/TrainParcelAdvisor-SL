package org.slr.TrainParcelAdvisorSL.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StationMasterDashboardResponse {
    private String stationCode;
    private String stationName;
    private long totalParcels;
    private long todaysBookings;
    private long todaysDeliveries;
    private BigDecimal todaysRevenue;
}
