package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.dto.ParcelTrackingEventResponse;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.ParcelManagementResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelTrackingResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.ParcelTypeResponse;

import java.time.LocalDate;
import java.util.List;

public interface ParcelService {
    ParcelCalculationResponse calculateCharges(ParcelCalculationRequest request);
    String bookParcel(ParcelBookingRequest request);
    List<ParcelTypeResponse> getParcelTypeDetails();
    ParcelTrackingResponse trackParcel(String trackingNumber);
    List<ParcelTrackingResponse> getParcelsBySenderNic(String senderNic);
    ParcelManagementResponse getAllParcels(String search, ParcelStatus status, LocalDate deliveryDate);
    void updateParcelStatus(String trackingNumber, ParcelStatus newStatus, String updatedBy, String remarks);
    List<ParcelTrackingEventResponse> getTrackingEvents(String trackingNumber);
}
