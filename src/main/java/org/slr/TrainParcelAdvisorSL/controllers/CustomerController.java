package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@AllArgsConstructor
public class CustomerController {

    private final ParcelService parcelService;

    @PostMapping("/parcel/calculate")
    public DefaultResponse calculateCharges(@RequestBody ParcelCalculationRequest request) {
        return DefaultResponse.success("Charges calculated", parcelService.calculateCharges(request));
    }

    @PostMapping("/parcel/book")
    public DefaultResponse bookParcel(@RequestBody ParcelBookingRequest request) {
        String trackingNumber = parcelService.bookParcel(request);
        return DefaultResponse.success("Parcel booked successfully. Tracking Number: " + trackingNumber, trackingNumber);
    }

    @GetMapping("/parcel/track/{trackingNumber}")
    public DefaultResponse trackParcel(@PathVariable String trackingNumber) {
        return DefaultResponse.success(parcelService.trackParcel(trackingNumber));
    }

    @GetMapping("/parcel/my-parcels/{nic}")
    public DefaultResponse myParcels(@PathVariable String nic) {
        return DefaultResponse.success(parcelService.getParcelsBySenderNic(nic));
    }

    @GetMapping("/parcel/track/{trackingNumber}/events")
    public DefaultResponse getTrackingEvents(@PathVariable String trackingNumber) {
        return DefaultResponse.success(parcelService.getTrackingEvents(trackingNumber));
    }
}
