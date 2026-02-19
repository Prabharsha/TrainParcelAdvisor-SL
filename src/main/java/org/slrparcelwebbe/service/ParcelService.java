package org.slrparcelwebbe.service;

import org.slrparcelwebbe.models.request.parcel.ParcelBookingRequest;
import org.slrparcelwebbe.models.request.parcel.ParcelCalculationRequest;
import org.slrparcelwebbe.models.response.parcel.ParcelCalculationResponse;
import org.slrparcelwebbe.models.response.parcel.ParcelTrackingResponse;
import org.slrparcelwebbe.models.response.user.ParcelTypeResponse;

import java.util.List;

public interface ParcelService {
    ParcelCalculationResponse calculateCharges(ParcelCalculationRequest request);
    String bookParcel(ParcelBookingRequest request);
    List<ParcelTypeResponse> getParcelTypeDetails();
    ParcelTrackingResponse trackParcel(String trackingNumber);
    List<ParcelTrackingResponse> getParcelsBySenderNic(String senderNic);
} 