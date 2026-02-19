package org.slrparcelwebbe.models.request.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StationRequest {
    @NotBlank(message = "Station code is required")
    private String code;
    
    @NotBlank(message = "Station name is required")
    private String name;
    
    @NotNull(message = "Distance multiplier is required")
    @Positive(message = "Distance multiplier must be positive")
    private Double distanceMultiplier;
    
    private String description;
    
    private boolean active = true;
} 