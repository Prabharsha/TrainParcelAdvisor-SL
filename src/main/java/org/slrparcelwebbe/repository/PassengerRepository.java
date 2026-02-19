package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassengerRepository extends JpaRepository<Passenger, Long> {

    /**
     * Find passengers by ticket booking ID
     */
    List<Passenger> findByTicketBookingId(Long ticketBookingId);

    /**
     * Find passengers by NIC or Passport
     */
    @Query("SELECT p FROM Passenger p " +
           "JOIN FETCH p.ticketBooking tb " +
           "WHERE p.nicOrPassport = :nicOrPassport " +
           "ORDER BY tb.createdDateTime DESC")
    List<Passenger> findByNicOrPassport(@Param("nicOrPassport") String nicOrPassport);
}
