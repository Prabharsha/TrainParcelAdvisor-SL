package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.models.request.admin.TrainRequest;
import org.slr.TrainParcelAdvisorSL.models.response.user.TrainListResponse;
import java.util.List;

public interface TrainService {
    List<TrainListResponse> getTrainList();
    TrainListResponse addTrain(TrainRequest request);
    TrainListResponse updateTrain(Long id, TrainRequest request);
    TrainListResponse changeTrainStatus(Long id, boolean active);
    void deleteTrain(Long id);
}
