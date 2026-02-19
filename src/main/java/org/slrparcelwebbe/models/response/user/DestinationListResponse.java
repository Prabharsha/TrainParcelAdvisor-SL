package org.slrparcelwebbe.models.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DestinationListResponse {
    private Long id;
    private String code;
    private String name;
    private double distanceMultiplier;
    private String description;
    private boolean active;
    private LocalDateTime createdDateTime;
    private LocalDateTime updatedDateTime;
} 