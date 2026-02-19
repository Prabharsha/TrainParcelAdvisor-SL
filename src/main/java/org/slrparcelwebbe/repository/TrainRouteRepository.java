package org.slrparcelwebbe.repository;

import org.slrparcelwebbe.entities.TrainRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrainRouteRepository extends JpaRepository<TrainRoute, Long> {

    /**
     * Find train routes by source, destination and travel date
     */
    @Query("SELECT tr FROM TrainRoute tr JOIN FETCH tr.train " +
           "WHERE tr.sourceStation = :source " +
           "AND tr.destinationStation = :destination " +
           "AND tr.travelDate = :travelDate " +
           "AND tr.active = true")
    List<TrainRoute> findAvailableRoutes(
        @Param("source") String sourceStation,
        @Param("destination") String destinationStation,
        @Param("travelDate") LocalDate travelDate
    );

    /**
     * Find a specific route by train ID and travel date
     */
    @Query("SELECT tr FROM TrainRoute tr JOIN FETCH tr.train " +
           "WHERE tr.train.id = :trainId " +
           "AND tr.travelDate = :travelDate " +
           "AND tr.sourceStation = :source " +
           "AND tr.destinationStation = :destination")
    Optional<TrainRoute> findByTrainAndDateAndStations(
        @Param("trainId") Long trainId,
        @Param("travelDate") LocalDate travelDate,
        @Param("source") String sourceStation,
        @Param("destination") String destinationStation
    );

    /**
     * Find all routes for a specific date
     */
    List<TrainRoute> findByTravelDateAndActiveTrue(LocalDate travelDate);

    /**
     * Find routes by train ID
     */
    @Query("SELECT tr FROM TrainRoute tr WHERE tr.train.id = :trainId AND tr.active = true")
    List<TrainRoute> findByTrainId(@Param("trainId") Long trainId);
}
