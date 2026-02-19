package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.Parcel;
import org.slrparcelwebbe.enums.ParcelStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    Optional<Parcel> findByTrackingNumber(String trackingNumber);
    List<Parcel> findBySenderNicOrderByCreatedDateTimeDesc(String senderNic);
    
    long countByDestination(String destination);
    
    long countByDestinationAndCreatedDateTimeBetween(
        String destination, LocalDateTime start, LocalDateTime end);
    
    long countByDestinationAndStatusAndUpdatedDateTimeBetween(
        String destination, ParcelStatus status, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COALESCE(SUM(p.totalCharge), 0) FROM Parcel p WHERE p.destination = :destination AND p.createdDateTime BETWEEN :start AND :end")
    BigDecimal sumPriceByDestinationAndCreatedDateTimeBetween(
        @Param("destination") String destination,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end);

    @Query("SELECT p FROM Parcel p WHERE p.startingDestination = :stationCode AND p.status = 'PENDING' ORDER BY p.createdDateTime DESC")
    List<Parcel> findLatestParcelsByStation(@Param("stationCode") String stationCode, Pageable pageable);

    @Query("SELECT p FROM Parcel p WHERE p.destination = :stationCode AND p.status NOT IN ('CANCELLED', 'REJECTED') ORDER BY p.createdDateTime DESC")
    List<Parcel> findByDestination(@Param("stationCode") String stationCode);

    @Query("SELECT p FROM Parcel p WHERE p.startingDestination = :stationCode AND p.status NOT IN ('CANCELLED', 'REJECTED') ORDER BY p.createdDateTime DESC")
    List<Parcel> findByStartingDestination(@Param("stationCode") String stationCode);

    @Query("SELECT p FROM Parcel p WHERE p.startingDestination = :stationCode AND p.status NOT IN ('CANCELLED', 'REJECTED') ORDER BY p.createdDateTime DESC")
    List<Parcel> findPendingParcelsByStartingDestination(@Param("stationCode") String stationCode);

    @Query("SELECT p FROM Parcel p WHERE p.destination = :stationCode OR p.startingDestination = :stationCode ORDER BY p.createdDateTime DESC")
    List<Parcel> findAllParcelsByStation(@Param("stationCode") String stationCode);
} 