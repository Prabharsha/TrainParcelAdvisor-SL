package org.slrparcelwebbe.controllers;

import lombok.AllArgsConstructor;
import org.slrparcelwebbe.models.request.parcel.ParcelBookingRequest;
import org.slrparcelwebbe.models.request.parcel.ParcelCalculationRequest;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.models.response.parcel.ParcelCalculationResponse;
import org.slrparcelwebbe.models.response.parcel.ParcelTrackingResponse;
import org.slrparcelwebbe.service.ParcelService;
import org.slrparcelwebbe.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/parcel")
@AllArgsConstructor
public class CustomerController {

    private final ParcelService parcelService;

    @PostMapping("/calculate")
    public ResponseEntity<DefaultResponse> calculateCharges(@RequestBody ParcelCalculationRequest request) {
        try {
            ParcelCalculationResponse charges = parcelService.calculateCharges(request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Charges calculated successfully",
                    charges));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @PostMapping("/book")
    public ResponseEntity<DefaultResponse> bookParcel(@RequestBody ParcelBookingRequest request) {
        try {
            String trackingNumber = parcelService.bookParcel(request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Parcel booked successfully",
                    trackingNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<DefaultResponse> trackParcel(@PathVariable String trackingNumber) {
        try {
            ParcelTrackingResponse parcel = parcelService.trackParcel(trackingNumber);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Parcel details retrieved successfully",
                    parcel));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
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
} 