package org.slrparcelwebbe.controllers;

import lombok.RequiredArgsConstructor;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.dto.StationMasterDashboardResponse;
import org.slrparcelwebbe.dto.StationParcelResponse;
import org.slrparcelwebbe.dto.UpdateParcelRequest;
import org.slrparcelwebbe.service.StationMasterDashboardService;
import org.slrparcelwebbe.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/station-master")
@RequiredArgsConstructor
//@PreAuthorize("hasRole('STATION_MASTER')")
public class StationMasterController {

    private final StationMasterDashboardService dashboardService;

    @GetMapping("/dashboard/{stationCode}")
    public ResponseEntity<DefaultResponse> getDashboard(@PathVariable String stationCode) {
        StationMasterDashboardResponse dashboardData = dashboardService.getDashboardData(stationCode);
        
        return ResponseEntity.ok(DefaultResponse.success(
            ResponseUtil.SUCCESS,
            "Dashboard data retrieved successfully",
            dashboardData
        ));
    }

    @GetMapping("/parcels/{stationCode}")
    public ResponseEntity<DefaultResponse> getLatestParcels(@PathVariable String stationCode) {
        List<StationParcelResponse> parcels = dashboardService.getLatestParcels(stationCode);
        
        return ResponseEntity.ok(DefaultResponse.success(
            ResponseUtil.SUCCESS,
            "Latest parcels retrieved successfully",
            parcels
        ));
    }

    @PostMapping("/parcel/update/{trackingNumber}")
    public ResponseEntity<DefaultResponse> updateParcel(
            @PathVariable String trackingNumber,
            @RequestBody UpdateParcelRequest request) {
        StationParcelResponse updatedParcel = dashboardService.updateParcel(trackingNumber, request);
        
        return ResponseEntity.ok(DefaultResponse.success(
            ResponseUtil.SUCCESS,
            "Parcel updated successfully",
            updatedParcel
        ));
    }

    @GetMapping("/parcels/destination/{stationCode}")
    public ResponseEntity<DefaultResponse> getParcelsByDestination(
            @PathVariable String stationCode) {
        List<StationParcelResponse> parcels = dashboardService.getParcelsByDestination(stationCode);
        
        return ResponseEntity.ok(DefaultResponse.success(
            ResponseUtil.SUCCESS,
            "Parcels retrieved successfully",
            parcels
        ));
    }

    @GetMapping("/parcels/outgoing/{stationCode}")
    public ResponseEntity<DefaultResponse> getOutgoingParcels(
            @PathVariable String stationCode) {
        List<StationParcelResponse> parcels = dashboardService.getOutgoingParcels(stationCode);
        
        return ResponseEntity.ok(DefaultResponse.success(
            ResponseUtil.SUCCESS,
            "Outgoing parcels retrieved successfully",
            parcels
        ));
    }

    @GetMapping("/parcels/all/{stationCode}")
    public ResponseEntity<DefaultResponse> getAllParcelsByStation(
            @PathVariable String stationCode) {
        List<StationParcelResponse> parcels = dashboardService.getAllParcelsByStation(stationCode);
        
        return ResponseEntity.ok(DefaultResponse.success(
            ResponseUtil.SUCCESS,
            "All parcels retrieved successfully",
            parcels
        ));
    }
} 