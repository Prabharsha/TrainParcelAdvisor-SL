package org.slr.TrainParcelAdvisorSL.models.response.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketBookingResponse {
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
    private BookingStatus status;
    private String seatClass;
    private String qrCodeContent;
    private String estimatedArrivalTime;
    private LocalDateTime createdDateTime;
}
