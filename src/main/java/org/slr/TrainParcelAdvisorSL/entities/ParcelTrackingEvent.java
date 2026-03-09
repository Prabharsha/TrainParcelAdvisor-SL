package org.slr.TrainParcelAdvisorSL.entities;

import jakarta.persistence.*;
import lombok.*;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelTrackingEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String trackingNumber;

    @Enumerated(EnumType.STRING)
    private ParcelStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParcelStatus newStatus;

    @Column(nullable = false)
    private String stationCode;

    private String stationName;

    @Column(nullable = false)
    private String updatedBy;

    private String remarks;

    @Column(nullable = false)
    private LocalDateTime eventTimestamp;

    @Column(nullable = false)
    private String scanMethod; // "QR_SCAN" or "MANUAL"
}
