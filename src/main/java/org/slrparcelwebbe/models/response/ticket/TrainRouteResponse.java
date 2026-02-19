package org.slrparcelwebbe.models.response.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainRouteResponse {
    private Long id;
    private Long trainId;
    private String trainNumber;
    private String trainName;
    private String sourceStation;
    private String destinationStation;
    private LocalDate travelDate;

    // Seat Information
    private Integer firstClassTotalSeats;
    private Integer firstClassAvailableSeats;
    private Integer secondClassTotalSeats;
    private Integer secondClassAvailableSeats;
    private Integer thirdClassTotalSeats;
    private Integer thirdClassAvailableSeats;

    // Pricing
    private Double firstClassPrice;
    private Double secondClassPrice;
    private Double thirdClassPrice;

    private boolean active;
    private LocalDateTime createdDateTime;
    private LocalDateTime updatedDateTime;
}
