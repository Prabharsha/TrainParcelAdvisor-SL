package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.TicketBooking;
import org.slrparcelwebbe.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketBookingRepository extends JpaRepository<TicketBooking, Long> {

    /**
     * Find booking by reference number
     */
    Optional<TicketBooking> findByBookingReference(String bookingReference);

    /**
     * Find all bookings by user ID
     */
    @Query("SELECT tb FROM TicketBooking tb " +
           "JOIN FETCH tb.trainRoute tr " +
           "JOIN FETCH tr.train " +
           "WHERE tb.user.id = :userId " +
           "ORDER BY tb.createdDateTime DESC")
    List<TicketBooking> findByUserId(@Param("userId") Long userId);

    /**
     * Find bookings by NIC/Passport
     */
    @Query("SELECT tb FROM TicketBooking tb " +
           "JOIN FETCH tb.trainRoute tr " +
           "JOIN FETCH tr.train " +
           "WHERE tb.bookedByNic = :nic " +
           "ORDER BY tb.createdDateTime DESC")
    List<TicketBooking> findByBookedByNic(@Param("nic") String nic);

    /**
     * Find bookings by email
     */
    @Query("SELECT tb FROM TicketBooking tb " +
           "JOIN FETCH tb.trainRoute tr " +
           "JOIN FETCH tr.train " +
           "WHERE tb.contactEmail = :email " +
           "ORDER BY tb.createdDateTime DESC")
    List<TicketBooking> findByContactEmail(@Param("email") String email);

    /**
     * Find bookings by status
     */
    List<TicketBooking> findByStatus(TicketStatus status);

    /**
     * Find bookings for a specific travel date
     */
    @Query("SELECT tb FROM TicketBooking tb " +
           "JOIN FETCH tb.trainRoute tr " +
           "JOIN FETCH tr.train " +
           "WHERE tr.travelDate = :travelDate " +
           "ORDER BY tb.createdDateTime DESC")
    List<TicketBooking> findByTravelDate(@Param("travelDate") LocalDate travelDate);

    /**
     * Count bookings by status
     */
    long countByStatus(TicketStatus status);
}
