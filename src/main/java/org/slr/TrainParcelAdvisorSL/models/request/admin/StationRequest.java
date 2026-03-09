package org.slr.TrainParcelAdvisorSL.models.request.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StationRequest {
    private String code;
    private String name;
    private double distanceMultiplier;
    private String description;
    private boolean active;
}
