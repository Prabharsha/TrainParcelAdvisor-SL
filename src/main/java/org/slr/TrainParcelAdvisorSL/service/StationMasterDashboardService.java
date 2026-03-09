package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.dto.QrScanUpdateRequest;
import org.slr.TrainParcelAdvisorSL.dto.StationMasterDashboardResponse;
import org.slr.TrainParcelAdvisorSL.dto.StationParcelResponse;
import org.slr.TrainParcelAdvisorSL.dto.UpdateParcelRequest;

import java.util.List;

public interface StationMasterDashboardService {
    StationMasterDashboardResponse getDashboardData(String stationCode);
    List<StationParcelResponse> getLatestParcels(String stationCode);
    StationParcelResponse updateParcel(String trackingNumber, UpdateParcelRequest request);
    List<StationParcelResponse> getParcelsByDestination(String stationCode);
    List<StationParcelResponse> getOutgoingParcels(String stationCode);
    List<StationParcelResponse> getAllParcelsByStation(String stationCode);

    // QR scan parcel handling
    StationParcelResponse scanAndLookupParcel(String trackingNumber);
    StationParcelResponse scanAndUpdateParcel(String trackingNumber, QrScanUpdateRequest request);
}
