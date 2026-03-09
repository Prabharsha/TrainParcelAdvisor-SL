package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parcel")
@AllArgsConstructor
public class ParcelController {

    private final ParcelService parcelService;

    @PostMapping("/calculate")
    public DefaultResponse calculateCharges(@RequestBody ParcelCalculationRequest request) {
        return DefaultResponse.success("Charges calculated", parcelService.calculateCharges(request));
    }

    @PostMapping("/book")
    public DefaultResponse bookParcel(@RequestBody ParcelBookingRequest request) {
        String trackingNumber = parcelService.bookParcel(request);
        return DefaultResponse.success("Parcel booked successfully", trackingNumber);
    }

    @GetMapping("/track/{trackingNumber}")
    public DefaultResponse trackParcel(@PathVariable String trackingNumber) {
        return DefaultResponse.success(parcelService.trackParcel(trackingNumber));
    }
}
