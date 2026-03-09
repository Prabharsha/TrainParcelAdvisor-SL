package org.slr.TrainParcelAdvisorSL.entities;

import jakarta.persistence.*;
import lombok.*;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "ticket_bookings")
public class TicketBooking extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bookingReference;

    @Column(nullable = false)
    private String passengerName;

    @Column(nullable = false)
    private String passengerNic;

    @Column(nullable = false)
    private String passengerMobile;

    @Column(nullable = false)
    private String passengerEmail;

    @Column(nullable = false)
    private String originStation;

    @Column(nullable = false)
    private String destinationStation;

    @Column(nullable = false)
    private String trainNumber;

    @Column(nullable = false)
    private LocalDate travelDate;

    @Column(nullable = false)
    private Integer numberOfPassengers;

    @Column(nullable = false)
    private Double totalFare;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    private String qrCodeContent;

    private String seatClass; // FIRST, SECOND, THIRD

    private String remarks;

    private LocalDateTime statusUpdatedAt;

    private String statusUpdatedBy;

    private String estimatedArrivalTime;
}
