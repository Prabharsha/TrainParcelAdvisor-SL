package org.slr.TrainParcelAdvisorSL.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateParcelRequest {
    private ParcelStatus status;
    private Double totalCharge;
    private String remarks;
}
