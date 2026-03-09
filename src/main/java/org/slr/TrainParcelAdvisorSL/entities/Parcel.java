package org.slr.TrainParcelAdvisorSL.entities;

import jakarta.persistence.*;
import lombok.*;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Parcel extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String trackingNumber;

    private String senderName;
    private String senderAddress;
    private String senderNic;
    private String senderMobile;
    private String senderEmail;
    private String startingDestination;
    private String destination;
    private String receiverName;
    private String receiverAddress;
    private String receiverEmail;
    private String parcelType;
    private Integer numberOfParcels;
    private LocalDate deliveryDate;
    private Double weightInKg;
    private String trainNumber;
    private Double totalCharge;

    @Enumerated(EnumType.STRING)
    private ParcelStatus status;

    private LocalDateTime statusUpdatedAt;
    private String statusUpdatedBy;
    private String remarks;
}
