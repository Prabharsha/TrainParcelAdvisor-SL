package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.Parcel;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    Optional<Parcel> findByTrackingNumber(String trackingNumber);
    List<Parcel> findBySenderNicOrderByCreatedDateTimeDesc(String senderNic);

    long countByStatus(ParcelStatus status);

    @Query("SELECT COALESCE(SUM(p.totalCharge), 0) FROM Parcel p")
    BigDecimal sumAllTotalCharges();

    @Query("SELECT p FROM Parcel p WHERE " +
            "(:status IS NULL OR p.status = :status) AND " +
            "(:deliveryDate IS NULL OR p.deliveryDate = :deliveryDate) AND " +
            "(:search IS NULL OR LOWER(p.trackingNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(p.senderName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(p.receiverName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(p.startingDestination) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(p.destination) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            " LOWER(p.senderNic) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "ORDER BY p.createdDateTime DESC")
    List<Parcel> findAllWithFilters(
            @Param("status") ParcelStatus status,
            @Param("deliveryDate") LocalDate deliveryDate,
            @Param("search") String search);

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

    // ─── Report & Analytics Queries ──────────────────────────────

    @Query("SELECT p FROM Parcel p WHERE " +
            "(:startDate IS NULL OR p.createdDateTime >= :startDate) AND " +
            "(:endDate IS NULL OR p.createdDateTime <= :endDate) AND " +
            "(:status IS NULL OR p.status = :status) AND " +
            "(:stationCode IS NULL OR p.destination = :stationCode OR p.startingDestination = :stationCode) " +
            "ORDER BY p.createdDateTime DESC")
    List<Parcel> findParcelsForReport(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") ParcelStatus status,
            @Param("stationCode") String stationCode);
}
