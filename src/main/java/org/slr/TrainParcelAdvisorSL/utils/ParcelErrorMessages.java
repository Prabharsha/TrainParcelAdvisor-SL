package org.slr.TrainParcelAdvisorSL.utils;

public class ParcelErrorMessages {

    private ParcelErrorMessages() {
        throw new IllegalStateException("This is a utility class");
    }

    // Validation Errors
    public static final String INVALID_WEIGHT = "Weight must be greater than 0";
    public static final String WEIGHT_EXCEEDS_LIMIT = "Weight exceeds maximum limit of 50kg";
    public static final String INVALID_PARCEL_COUNT = "Number of parcels must be at least 1";
    public static final String PARCEL_COUNT_EXCEEDS_LIMIT = "Number of parcels exceeds maximum limit of 10";
    public static final String INVALID_MOBILE = "Invalid mobile number format";
    public static final String INVALID_NIC = "Invalid NIC format";
    public static final String INVALID_DATE = "Delivery date is required";
    public static final String DATE_IN_PAST = "Delivery date must be in the future";
    public static final String SENDER_NAME_REQUIRED = "Sender name is required";
    public static final String RECEIVER_NAME_REQUIRED = "Receiver name is required";

    // Business Logic Errors
    public static final String DESTINATION_NOT_FOUND = "Destination not found";
    public static final String PARCEL_TYPE_NOT_FOUND = "Parcel type not found";
    public static final String PRICE_CONFIG_NOT_FOUND = "Price configuration not found";
    public static final String TRAIN_NOT_FOUND = "Train not found";
    public static final String NO_ACTIVE_PRICE_CONFIG = "No active price configuration found";

    // Not Found Errors
    public static final String PARCEL_NOT_FOUND = "Parcel not found";
    public static final String TRACKING_NUMBER_NOT_FOUND = "No parcel found with this tracking number";

    // System Error
    public static final String BOOKING_FAILED = "Failed to book parcel. Please try again later";
    public static final String CALCULATION_FAILED = "Failed to calculate charges. Please try again later";
    public static final String TRACKING_FAILED = "Failed to track parcel. Please try again later";
}
