package org.slrparcelwebbe.models.request.ticket;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketBookingRequest {

    @NotNull(message = "Train route ID is required")
    private Long trainRouteId;

    @NotBlank(message = "Ticket class is required")
    @Pattern(regexp = "^(FIRST_CLASS|SECOND_CLASS|THIRD_CLASS)$",
             message = "Ticket class must be FIRST_CLASS, SECOND_CLASS, or THIRD_CLASS")
    private String ticketClass;

    @NotNull(message = "Number of seats is required")
    @Min(value = 1, message = "At least 1 seat must be booked")
    @Max(value = 10, message = "Maximum 10 seats can be booked at once")
    private Integer numberOfSeats;

    @NotEmpty(message = "At least one passenger is required")
    @Size(max = 10, message = "Maximum 10 passengers can be booked at once")
    @Valid
    private List<PassengerRequest> passengers;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;

    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String contactPhone;

    @NotBlank(message = "Booked by name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String bookedByName;

    @Pattern(regexp = "^[0-9]{9}[vVxX]?$|^[0-9]{12}$", message = "Invalid NIC format")
    private String bookedByNic;

    private String remarks;
}
