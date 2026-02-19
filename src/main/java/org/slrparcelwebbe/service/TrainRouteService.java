package org.slrparcelwebbe.service;

import org.slrparcelwebbe.models.request.admin.TrainRouteRequest;
import org.slrparcelwebbe.models.response.ticket.TrainRouteResponse;

import java.time.LocalDate;
import java.util.List;

public interface TrainRouteService {

    /**
     * Create a new train route (Admin)
     * @param request Route details
     * @return Created route
     */
    TrainRouteResponse createTrainRoute(TrainRouteRequest request);

    /**
     * Update an existing train route (Admin)
     * @param id Route ID
     * @param request Updated details
     * @return Updated route
     */
    TrainRouteResponse updateTrainRoute(Long id, TrainRouteRequest request);

    /**
     * Delete a train route (Admin)
     * @param id Route ID
     */
    void deleteTrainRoute(Long id);

    /**
     * Get all train routes
     * @return List of routes
     */
    List<TrainRouteResponse> getAllTrainRoutes();

    /**
     * Get routes by train ID
     * @param trainId The train ID
     * @return List of routes
     */
    List<TrainRouteResponse> getRoutesByTrainId(Long trainId);

    /**
     * Get route by ID
     * @param id Route ID
     * @return Route details
     */
    TrainRouteResponse getTrainRouteById(Long id);

    /**
     * Change route status
     * @param id Route ID
     * @param active New status
     * @return Updated route
     */
    TrainRouteResponse changeRouteStatus(Long id, boolean active);
}
