package org.slrparcelwebbe.models.response.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketBookingResponse {
    private Long id;
    private String bookingReference;

    // Train Information
    private String trainNumber;
    private String trainName;
    private String sourceStation;
    private String destinationStation;
    private LocalDate travelDate;
    private LocalTime departureTime;
    private LocalTime arrivalTime;

    // Booking Information
    private String ticketClass;
    private Integer numberOfSeats;
    private Double totalPrice;
    private String status;

    // Passengers
    private List<PassengerResponse> passengers;

    // Contact Information
    private String contactEmail;
    private String contactPhone;
    private String bookedByName;
    private String bookedByNic;

    // Timestamps
    private LocalDateTime bookedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private String remarks;
}
