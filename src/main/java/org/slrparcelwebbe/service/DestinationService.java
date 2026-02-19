package org.slrparcelwebbe.service;

import org.slrparcelwebbe.models.request.admin.StationRequest;
import org.slrparcelwebbe.models.response.admin.StationResponse;
import org.slrparcelwebbe.models.response.user.DestinationListResponse;
import java.util.List;

public interface DestinationService {
    /**
     * Get list of all destinations
     * @return List of destination details
     */
    List<DestinationListResponse> getDestinationList();

    /**
     * Add a new station
     * @param request Station details
     * @return Created station details
     */
    StationResponse addStation(StationRequest request);

    /**
     * Update an existing station
     * @param id Station ID
     * @param request Updated station details
     * @return Updated station details
     */
    StationResponse updateStation(Long id, StationRequest request);

    /**
     * Change station status (active/inactive)
     * @param id Station ID
     * @param active New status
     * @return Updated station details
     */
    StationResponse changeStationStatus(Long id, boolean active);

    /**
     * Delete a station
     * @param id Station ID
     */
    void deleteStation(Long id);
} 