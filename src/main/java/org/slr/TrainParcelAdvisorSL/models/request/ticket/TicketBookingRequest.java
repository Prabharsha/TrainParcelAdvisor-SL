package org.slr.TrainParcelAdvisorSL.models.request.ticket;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketBookingRequest {
    @NotBlank(message = "Passenger name is required")
    private String passengerName;

    @NotBlank(message = "Passenger NIC is required")
    private String passengerNic;

    @NotBlank(message = "Passenger mobile is required")
    private String passengerMobile;

    @NotBlank(message = "Passenger email is required")
    @Email(message = "Invalid email format")
    private String passengerEmail;

    @NotBlank(message = "Origin station is required")
    private String originStation;

    @NotBlank(message = "Destination station is required")
    private String destinationStation;

    @NotBlank(message = "Train number is required")
    private String trainNumber;

    @NotNull(message = "Travel date is required")
    @Future(message = "Travel date must be in the future")
    private LocalDate travelDate;

    @NotNull(message = "Number of passengers is required")
    @Min(value = 1, message = "At least 1 passenger is required")
    @Max(value = 10, message = "Maximum 10 passengers per booking")
    private Integer numberOfPassengers;

    private String seatClass; // FIRST, SECOND, THIRD
}
