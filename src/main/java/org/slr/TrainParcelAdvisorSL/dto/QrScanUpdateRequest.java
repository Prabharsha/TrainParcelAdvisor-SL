package org.slr.TrainParcelAdvisorSL.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrScanUpdateRequest {
    private ParcelStatus status;
    private String remarks;
    private String stationCode;
    private String updatedBy;
    private String scanMethod; // "QR_SCAN" or "MANUAL"
}
