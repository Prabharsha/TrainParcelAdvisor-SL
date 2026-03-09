package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.models.request.admin.StationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.StationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.DestinationListResponse;
import java.util.List;

public interface DestinationService {
    List<DestinationListResponse> getDestinationList();
    StationResponse addStation(StationRequest request);
    StationResponse updateStation(Long id, StationRequest request);
    StationResponse changeStationStatus(Long id, boolean active);
    void deleteStation(Long id);
}
