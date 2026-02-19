package org.slrparcelwebbe.entities;

import jakarta.persistence.*;
import lombok.*;
import org.slrparcelwebbe.enums.TicketClass;

import java.time.LocalDate;

/**
 * Entity representing a specific train route on a specific date with seat availability
 */
@Entity
@Table(name = "train_routes",
    uniqueConstraints = @UniqueConstraint(columnNames = {"train_id", "travel_date", "source_station", "destination_station"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainRoute extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @Column(name = "source_station", nullable = false)
    private String sourceStation;

    @Column(name = "destination_station", nullable = false)
    private String destinationStation;

    @Column(name = "travel_date", nullable = false)
    private LocalDate travelDate;

    // Seat availability for each class
    @Column(name = "first_class_total_seats", nullable = false)
    @Builder.Default
    private Integer firstClassTotalSeats = 50;

    @Column(name = "first_class_available_seats", nullable = false)
    @Builder.Default
    private Integer firstClassAvailableSeats = 50;

    @Column(name = "second_class_total_seats", nullable = false)
    @Builder.Default
    private Integer secondClassTotalSeats = 100;

    @Column(name = "second_class_available_seats", nullable = false)
    @Builder.Default
    private Integer secondClassAvailableSeats = 100;

    @Column(name = "third_class_total_seats", nullable = false)
    @Builder.Default
    private Integer thirdClassTotalSeats = 150;

    @Column(name = "third_class_available_seats", nullable = false)
    @Builder.Default
    private Integer thirdClassAvailableSeats = 150;

    // Pricing per class
    @Column(name = "first_class_price", nullable = false)
    private Double firstClassPrice;

    @Column(name = "second_class_price", nullable = false)
    private Double secondClassPrice;

    @Column(name = "third_class_price", nullable = false)
    private Double thirdClassPrice;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    /**
     * Reduce available seats for a given class
     */
    public boolean reserveSeats(TicketClass ticketClass, int seats) {
        switch (ticketClass) {
            case FIRST_CLASS:
                if (firstClassAvailableSeats >= seats) {
                    firstClassAvailableSeats -= seats;
                    return true;
                }
                break;
            case SECOND_CLASS:
                if (secondClassAvailableSeats >= seats) {
                    secondClassAvailableSeats -= seats;
                    return true;
                }
                break;
            case THIRD_CLASS:
                if (thirdClassAvailableSeats >= seats) {
                    thirdClassAvailableSeats -= seats;
                    return true;
                }
                break;
        }
        return false;
    }

    /**
     * Release seats when a ticket is cancelled
     */
    public void releaseSeats(TicketClass ticketClass, int seats) {
        switch (ticketClass) {
            case FIRST_CLASS:
                firstClassAvailableSeats = Math.min(firstClassAvailableSeats + seats, firstClassTotalSeats);
                break;
            case SECOND_CLASS:
                secondClassAvailableSeats = Math.min(secondClassAvailableSeats + seats, secondClassTotalSeats);
                break;
            case THIRD_CLASS:
                thirdClassAvailableSeats = Math.min(thirdClassAvailableSeats + seats, thirdClassTotalSeats);
                break;
        }
    }

    /**
     * Get available seats for a specific class
     */
    public Integer getAvailableSeats(TicketClass ticketClass) {
        switch (ticketClass) {
            case FIRST_CLASS: return firstClassAvailableSeats;
            case SECOND_CLASS: return secondClassAvailableSeats;
            case THIRD_CLASS: return thirdClassAvailableSeats;
            default: return 0;
        }
    }

    /**
     * Get price for a specific class
     */
    public Double getPrice(TicketClass ticketClass) {
        switch (ticketClass) {
            case FIRST_CLASS: return firstClassPrice;
            case SECOND_CLASS: return secondClassPrice;
            case THIRD_CLASS: return thirdClassPrice;
            default: return 0.0;
        }
    }
}
