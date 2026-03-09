package org.slr.TrainParcelAdvisorSL.models.response.parcel;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelCalculationResponse {
    private Double baseRate;
    private Double weightCharge;
    private Double typeCharge;
    private Double total;
    private String currency;
}
