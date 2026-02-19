package org.slrparcelwebbe.service;

import org.slrparcelwebbe.models.request.admin.TrainRequest;
import org.slrparcelwebbe.models.response.user.TrainListResponse;
import java.util.List;

public interface TrainService {
    /**
     * Get list of all trains
     * @return List of train details
     */
    List<TrainListResponse> getTrainList();

    /**
     * Add a new train
     * @param request Train details
     * @return Created train details
     */
    TrainListResponse addTrain(TrainRequest request);

    /**
     * Update an existing train
     * @param id Train ID
     * @param request Updated train details
     * @return Updated train details
     */
    TrainListResponse updateTrain(Long id, TrainRequest request);

    /**
     * Change train status (active/inactive)
     * @param id Train ID
     * @param active New status
     * @return Updated train details
     */
    TrainListResponse changeTrainStatus(Long id, boolean active);

    /**
     * Delete a train
     * @param id Train ID
     */
    void deleteTrain(Long id);
} 