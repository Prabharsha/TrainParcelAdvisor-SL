package org.slrparcelwebbe.entities;

import jakarta.persistence.*;
import lombok.*;
import org.slrparcelwebbe.enums.TicketClass;
import org.slrparcelwebbe.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a passenger ticket booking
 */
@Entity
@Table(name = "ticket_bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketBooking extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_reference", unique = true, nullable = false)
    private String bookingReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "train_route_id", nullable = false)
    private TrainRoute trainRoute;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketClass ticketClass;

    @Column(nullable = false)
    private Integer numberOfSeats;

    @Column(nullable = false)
    private Double totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TicketStatus status = TicketStatus.BOOKED;

    @OneToMany(mappedBy = "ticketBooking", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Passenger> passengers = new ArrayList<>();

    // Contact Information
    @Column(nullable = false)
    private String contactEmail;

    @Column(nullable = false)
    private String contactPhone;

    @Column(name = "booked_by_name", nullable = false)
    private String bookedByName;

    @Column(name = "booked_by_nic")
    private String bookedByNic;

    // Cancellation details
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancelled_by")
    private String cancelledBy;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "remarks")
    private String remarks;

    /**
     * Add a passenger to this booking
     */
    public void addPassenger(Passenger passenger) {
        passengers.add(passenger);
        passenger.setTicketBooking(this);
    }

    /**
     * Remove a passenger from this booking
     */
    public void removePassenger(Passenger passenger) {
        passengers.remove(passenger);
        passenger.setTicketBooking(null);
    }
}
