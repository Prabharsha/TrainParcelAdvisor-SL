package org.slr.TrainParcelAdvisorSL.repository;

import org.slr.TrainParcelAdvisorSL.entities.ParcelTrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParcelTrackingEventRepository extends JpaRepository<ParcelTrackingEvent, Long> {
    List<ParcelTrackingEvent> findByTrackingNumberOrderByEventTimestampAsc(String trackingNumber);
    List<ParcelTrackingEvent> findByStationCodeOrderByEventTimestampDesc(String stationCode);
}
