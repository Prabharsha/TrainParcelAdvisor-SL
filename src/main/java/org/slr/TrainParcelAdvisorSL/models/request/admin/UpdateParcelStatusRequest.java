package org.slr.TrainParcelAdvisorSL.models.request.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateParcelStatusRequest {
    private ParcelStatus status;
    private String updatedBy;
    private String remarks;
}

