package org.slrparcelwebbe.controllers;

import lombok.AllArgsConstructor;
import org.slrparcelwebbe.models.request.Login.UserLoginCredentialsRequest;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.models.response.user.DestinationListResponse;
import org.slrparcelwebbe.models.response.user.ParcelTypeResponse;
import org.slrparcelwebbe.models.response.user.TrainListResponse;
import org.slrparcelwebbe.models.response.parcel.ParcelTrackingResponse;
import org.slrparcelwebbe.service.DestinationService;
import org.slrparcelwebbe.service.UserService;
import org.slrparcelwebbe.service.TrainService;
import org.slrparcelwebbe.service.ParcelService;
import org.slrparcelwebbe.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@AllArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final TrainService trainService;
    private final DestinationService destinationService;
    private final ParcelService parcelService;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @PostMapping(path = "/login")
    public ResponseEntity<DefaultResponse> userLogin(@RequestBody UserLoginCredentialsRequest userLoginCredentialsRequest) {
        DefaultResponse response = userService.login(userLoginCredentialsRequest);
        return responseHandler(response);
    }

    @GetMapping("/trains")
    public ResponseEntity<DefaultResponse> getTrainList() {
        try {
            List<TrainListResponse> trains = trainService.getTrainList();
            return ResponseEntity.ok(DefaultResponse.success(ResponseUtil.SUCCESS, "Train list retrieved successfully", trains));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving train list: " + e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, "Failed to retrieve train list"));
        }
    }

    @GetMapping("/destinations")
    public ResponseEntity<DefaultResponse> getDestinationList() {
        try {
            List<DestinationListResponse> destinations = destinationService.getDestinationList();
            return ResponseEntity.ok(DefaultResponse.success(ResponseUtil.SUCCESS, "Destination list retrieved successfully", destinations));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving destination list: " + e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, "Failed to retrieve destination list"));
        }
    }

    @GetMapping("/parcel-types")
    public ResponseEntity<DefaultResponse> getParcelTypes() {
        try {
            List<ParcelTypeResponse> parcelTypes = parcelService.getParcelTypeDetails();
            return ResponseEntity.ok(DefaultResponse.success(ResponseUtil.SUCCESS, "Parcel types retrieved successfully", parcelTypes));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving parcel types: " + e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, "Failed to retrieve parcel types"));
        }
    }

    @GetMapping("/my-parcels")
    public ResponseEntity<DefaultResponse> getMyParcels(@RequestParam String senderNic) {
        try {
            List<ParcelTrackingResponse> parcels = parcelService.getParcelsBySenderNic(senderNic);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Parcels retrieved successfully",
                    parcels));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    private ResponseEntity<DefaultResponse> responseHandler(DefaultResponse response) {
        return getDefaultResponseResponseEntity(response);
    }

    static ResponseEntity<DefaultResponse> getDefaultResponseResponseEntity(DefaultResponse response) {
        if (response.getCode() == ResponseUtil.SUCCESS_CODE) {
            return ResponseEntity.ok(DefaultResponse.success(ResponseUtil.SUCCESS, response.getMessage(), response.getData()));
        } else if (response.getCode() == ResponseUtil.FAILED_CODE) {
            return ResponseEntity.badRequest().body(DefaultResponse.error(ResponseUtil.FAILED, response.getMessage()));
        } else {
            return ResponseEntity.internalServerError().body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, response.getMessage()));
        }
    }
}
