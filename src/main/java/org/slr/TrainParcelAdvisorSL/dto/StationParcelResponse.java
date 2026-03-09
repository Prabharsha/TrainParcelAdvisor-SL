package org.slr.TrainParcelAdvisorSL.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StationParcelResponse {
    private String trackingNumber;
    private String senderName;
    private String senderMobile;
    private String senderEmail;
    private String startingDestination;
    private String destination;
    private String receiverName;
    private String receiverEmail;
    private String parcelType;
    private Integer numberOfParcels;
    private LocalDate deliveryDate;
    private Double weightInKg;
    private String trainNumber;
    private Double totalCharge;
    private ParcelStatus status;
    private LocalDateTime statusUpdatedAt;
    private String statusUpdatedBy;
    private String remarks;
    private LocalDateTime createdDateTime;
}
