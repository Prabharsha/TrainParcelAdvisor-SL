package org.slr.TrainParcelAdvisorSL.dto;

import lombok.*;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelTrackingEventResponse {
    private Long id;
    private String trackingNumber;
    private ParcelStatus previousStatus;
    private ParcelStatus newStatus;
    private String stationCode;
    private String stationName;
    private String updatedBy;
    private String remarks;
    private LocalDateTime eventTimestamp;
    private String scanMethod;
}
