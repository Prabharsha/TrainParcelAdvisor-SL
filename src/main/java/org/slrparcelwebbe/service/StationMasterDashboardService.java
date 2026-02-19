package org.slrparcelwebbe.service;

import org.slrparcelwebbe.dto.StationMasterDashboardResponse;
import org.slrparcelwebbe.dto.StationParcelResponse;
import org.slrparcelwebbe.dto.UpdateParcelRequest;

import java.util.List;

public interface StationMasterDashboardService {
    StationMasterDashboardResponse getDashboardData(String stationCode);
    List<StationParcelResponse> getLatestParcels(String stationCode);
    StationParcelResponse updateParcel(String trackingNumber, UpdateParcelRequest request);
    List<StationParcelResponse> getParcelsByDestination(String stationCode);
    List<StationParcelResponse> getOutgoingParcels(String stationCode);
    List<StationParcelResponse> getAllParcelsByStation(String stationCode);
} 