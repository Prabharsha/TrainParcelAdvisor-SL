package org.slr.TrainParcelAdvisorSL.models.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainListResponse {
    private Long id;
    private String trainNumber;
    private String name;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private String departureStation;
    private String destinationStation;
    private boolean active;
    private LocalDateTime createdDateTime;
    private LocalDateTime updatedDateTime;
}
