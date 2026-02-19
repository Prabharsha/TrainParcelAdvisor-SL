package org.slrparcelwebbe.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing a passenger in a ticket booking
 */
@Entity
@Table(name = "passengers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Passenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String nicOrPassport;

    @Column(nullable = false)
    private Integer age;

    @Column
    private String gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_booking_id", nullable = false)
    private TicketBooking ticketBooking;
}
