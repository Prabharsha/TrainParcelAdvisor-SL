package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.TicketBooking;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketBookingRepository extends JpaRepository<TicketBooking, Long> {
    Optional<TicketBooking> findByBookingReference(String bookingReference);
    List<TicketBooking> findByPassengerNicOrderByCreatedDateTimeDesc(String passengerNic);
    List<TicketBooking> findByTrainNumberAndTravelDate(String trainNumber, LocalDate travelDate);
    long countByStatus(BookingStatus status);
    long countByTravelDate(LocalDate travelDate);

    @Query("SELECT COALESCE(SUM(t.totalFare), 0) FROM TicketBooking t")
    BigDecimal sumAllTotalFares();

    @Query("SELECT t FROM TicketBooking t WHERE " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:seatClass IS NULL OR UPPER(t.seatClass) = UPPER(:seatClass)) AND " +
            "(:travelDate IS NULL OR t.travelDate = :travelDate) AND " +
            "(:search IS NULL OR LOWER(t.bookingReference) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(t.passengerName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(t.passengerNic) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(t.trainNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(t.originStation) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(t.destinationStation) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "ORDER BY t.createdDateTime DESC")
    List<TicketBooking> findAllWithFilters(
            @Param("status") BookingStatus status,
            @Param("seatClass") String seatClass,
            @Param("travelDate") LocalDate travelDate,
            @Param("search") String search);
}
