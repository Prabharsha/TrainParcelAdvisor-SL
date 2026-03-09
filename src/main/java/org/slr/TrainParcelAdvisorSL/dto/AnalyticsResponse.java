package org.slr.TrainParcelAdvisorSL.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    private SummaryStats summary;
    private List<DailyStats> dailyTrends;
    private List<StatusDistribution> statusDistribution;
    private List<StationStats> topStations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryStats {
        private long totalParcels;
        private BigDecimal totalRevenue;
        private double avgWeight;
        private long deliveredCount;
        private long pendingCount;
        private long inTransitCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyStats {
        private String date;
        private long parcelCount;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusDistribution {
        private String status;
        private long count;
        private double percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StationStats {
        private String stationCode;
        private String stationName;
        private long parcelCount;
        private BigDecimal revenue;
    }
}
