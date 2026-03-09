package org.slr.TrainParcelAdvisorSL.enums;

public enum BookingStatus {
    PENDING,        // Initial status when ticket is booked
    CONFIRMED,      // When booking is confirmed
    CANCELLED,      // If booking is cancelled
    COMPLETED,      // When journey is completed
    NO_SHOW         // If passenger didn't show up
}
