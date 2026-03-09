package org.slr.TrainParcelAdvisorSL.models.request.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainRequest {
    private String trainNumber;
    private String name;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private String departureStation;
    private String destinationStation;
    private Boolean active;
}
