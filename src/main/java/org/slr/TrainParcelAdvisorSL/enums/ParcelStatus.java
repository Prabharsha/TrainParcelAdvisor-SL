package org.slr.TrainParcelAdvisorSL.enums;

public enum ParcelStatus {
    PENDING,           // Initial status when parcel is booked
    ACCEPTED,         // When station master accepts the parcel
    IN_TRANSIT,      // When parcel is on the train
    ARRIVED,         // When parcel reaches destination station
    READY_FOR_PICKUP, // When parcel is ready for pickup at destination
    DELIVERED,       // When parcel is delivered to receiver
    CANCELLED,       // If order is cancelled
    REJECTED         // If station master rejects the parcel
}
