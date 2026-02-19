package org.slrparcelwebbe.models.request.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainRouteRequest {

    @NotNull(message = "Train ID is required")
    private Long trainId;

    @NotNull(message = "Source station is required")
    private String sourceStation;

    @NotNull(message = "Destination station is required")
    private String destinationStation;

    @NotNull(message = "Travel date is required")
    private LocalDate travelDate;

    @NotNull(message = "First class total seats is required")
    @Min(value = 1, message = "Must have at least 1 seat")
    private Integer firstClassTotalSeats;

    @NotNull(message = "Second class total seats is required")
    @Min(value = 1, message = "Must have at least 1 seat")
    private Integer secondClassTotalSeats;

    @NotNull(message = "Third class total seats is required")
    @Min(value = 1, message = "Must have at least 1 seat")
    private Integer thirdClassTotalSeats;

    @NotNull(message = "First class price is required")
    @Min(value = 0, message = "Price must be positive")
    private Double firstClassPrice;

    @NotNull(message = "Second class price is required")
    @Min(value = 0, message = "Price must be positive")
    private Double secondClassPrice;

    @NotNull(message = "Third class price is required")
    @Min(value = 0, message = "Price must be positive")
    private Double thirdClassPrice;

    @NotNull(message = "Active status is required")
    private Boolean active;
}
