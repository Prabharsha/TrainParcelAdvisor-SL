package org.slrparcelwebbe.service;

import org.slrparcelwebbe.models.request.ticket.TrainSearchRequest;
import org.slrparcelwebbe.models.response.ticket.TrainAvailabilityResponse;

import java.time.LocalDate;
import java.util.List;

public interface TrainSearchService {

    /**
     * Search available trains based on source, destination and travel date
     * @param request Search criteria
     * @return List of available trains with seat availability
     */
    List<TrainAvailabilityResponse> searchTrains(TrainSearchRequest request);

    /**
     * Get train availability for a specific route ID
     * @param trainRouteId The train route ID
     * @return Train availability details
     */
    TrainAvailabilityResponse getTrainRouteAvailability(Long trainRouteId);

    /**
     * Get all trains for a specific date
     * @param travelDate The travel date
     * @return List of all trains scheduled for that date
     */
    List<TrainAvailabilityResponse> getTrainsByDate(LocalDate travelDate);
}
