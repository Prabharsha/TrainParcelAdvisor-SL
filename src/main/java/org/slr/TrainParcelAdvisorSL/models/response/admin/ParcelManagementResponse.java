package org.slr.TrainParcelAdvisorSL.models.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelManagementResponse {

    private Stats stats;
    private List<ParcelListItem> parcels;
    private long totalCount;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Stats {
        private long totalParcels;
        private long pending;
        private long inTransit;
        private long delivered;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParcelListItem {
        private Long id;
        private String trackingNumber;
        private String senderName;
        private String senderNic;
        private String senderMobile;
        private String receiverName;
        private String startingDestination;
        private String destination;
        private Double weightInKg;
        private LocalDate deliveryDate;
        private Double totalCharge;
        private String trainNumber;
        private Integer numberOfParcels;
        private String parcelType;
        private ParcelStatus status;
        private LocalDateTime statusUpdatedAt;
        private String statusUpdatedBy;
        private String remarks;
        private LocalDateTime createdDateTime;
    }
}

