package org.slrparcelwebbe.models.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelTypeResponse {
    private String code;
    private String name;
    private double multiplier;
    private String description;
    private boolean active;
} 