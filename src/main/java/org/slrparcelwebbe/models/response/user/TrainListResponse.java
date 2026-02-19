package org.slrparcelwebbe.models.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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