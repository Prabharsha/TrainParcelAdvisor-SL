package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.dto.QrScanUpdateRequest;
import org.slr.TrainParcelAdvisorSL.dto.UpdateParcelRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.StationMasterDashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/station-master")
@AllArgsConstructor
public class StationMasterController {

    private final StationMasterDashboardService stationMasterDashboardService;

    @GetMapping("/dashboard/{stationCode}")
    public DefaultResponse getDashboard(@PathVariable String stationCode) {
        return DefaultResponse.success(stationMasterDashboardService.getDashboardData(stationCode));
    }

    @GetMapping("/parcels/latest/{stationCode}")
    public DefaultResponse getLatestParcels(@PathVariable String stationCode) {
        return DefaultResponse.success(stationMasterDashboardService.getLatestParcels(stationCode));
    }

    @PutMapping("/parcels/{trackingNumber}")
    public DefaultResponse updateParcel(@PathVariable String trackingNumber,
                                       @RequestBody UpdateParcelRequest request) {
        return DefaultResponse.success("Parcel updated", stationMasterDashboardService.updateParcel(trackingNumber, request));
    }

    @GetMapping("/parcels/incoming/{stationCode}")
    public DefaultResponse getIncomingParcels(@PathVariable String stationCode) {
        return DefaultResponse.success(stationMasterDashboardService.getParcelsByDestination(stationCode));
    }

    @GetMapping("/parcels/outgoing/{stationCode}")
    public DefaultResponse getOutgoingParcels(@PathVariable String stationCode) {
        return DefaultResponse.success(stationMasterDashboardService.getOutgoingParcels(stationCode));
    }

    @GetMapping("/parcels/all/{stationCode}")
    public DefaultResponse getAllParcels(@PathVariable String stationCode) {
        return DefaultResponse.success(stationMasterDashboardService.getAllParcelsByStation(stationCode));
    }

    @GetMapping("/parcels/scan/{trackingNumber}")
    public DefaultResponse scanAndLookupParcel(@PathVariable String trackingNumber) {
        return DefaultResponse.success("Parcel found", stationMasterDashboardService.scanAndLookupParcel(trackingNumber));
    }

    @PostMapping("/parcels/scan/{trackingNumber}/update")
    public DefaultResponse scanAndUpdateParcel(@PathVariable String trackingNumber,
                                               @RequestBody QrScanUpdateRequest request) {
        return DefaultResponse.success("Parcel status updated via scan",
                stationMasterDashboardService.scanAndUpdateParcel(trackingNumber, request));
    }
}
