package org.slr.TrainParcelAdvisorSL.models.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelTypeResponse {
    private Long id;
    private String code;
    private String name;
    private double multiplier;
    private String description;
    private boolean active;
}
