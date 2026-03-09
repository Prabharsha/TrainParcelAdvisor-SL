package org.slr.TrainParcelAdvisorSL.models.response.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketCalculationResponse {
    private Double baseFare;
    private Double distanceCharge;
    private Double classMultiplierCharge;
    private Double totalFare;
    private String currency;
    private String estimatedDuration;
}
