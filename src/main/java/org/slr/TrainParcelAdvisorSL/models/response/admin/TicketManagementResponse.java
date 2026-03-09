package org.slr.TrainParcelAdvisorSL.models.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketManagementResponse {

    private Stats stats;
    private List<TicketListItem> tickets;
    private long totalCount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Stats {
        private long totalTickets;
        private long activeBookings;
        private long completed;
        private double totalRevenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketListItem {
        private Long id;
        private String bookingReference;
        private String passengerName;
        private String passengerNic;
        private String passengerMobile;
        private String passengerEmail;
        private String originStation;
        private String destinationStation;
        private String trainNumber;
        private LocalDate travelDate;
        private Integer numberOfPassengers;
        private Double totalFare;
        private String seatClass;
        private BookingStatus status;
        private LocalDateTime statusUpdatedAt;
        private String remarks;
        private LocalDateTime createdDateTime;
    }
}

