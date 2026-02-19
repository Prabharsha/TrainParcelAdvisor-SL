package org.slrparcelwebbe.utils;

public class ParcelErrorMessages {
    // Validation errors
    public static final String INVALID_WEIGHT = "Parcel weight must be between 0.1 and 50 kilograms";
    public static final String INVALID_PARCEL_COUNT = "Number of parcels must be between 1 and 10";
    public static final String INVALID_DESTINATION = "Selected destination is not available";
    public static final String INVALID_PARCEL_TYPE = "Selected parcel type is not available";
    public static final String INVALID_TRAIN = "Selected train is not available";
    public static final String INVALID_TRACKING_NUMBER = "Invalid tracking number provided";
    public static final String INVALID_MOBILE = "Invalid mobile number format";
    public static final String INVALID_NIC = "Invalid NIC format";

    // Business logic errors
    public static final String DESTINATION_INACTIVE = "Selected destination is currently not operational";
    public static final String PARCEL_TYPE_INACTIVE = "Selected parcel type is currently not available";
    public static final String TRAIN_INACTIVE = "Selected train is currently not in service";
    public static final String TRAIN_FULL = "Selected train has reached its parcel capacity";
    public static final String INVALID_DELIVERY_DATE = "Delivery date must be at least one day ahead";
    public static final String SENDER_RECEIVER_SAME = "Sender and receiver cannot be the same person";
    public static final String PRICING_ERROR = "Unable to calculate parcel charges. Please try again later";
    
    // Not found errors
    public static final String PARCEL_NOT_FOUND = "No parcel found with the provided tracking number";
    public static final String NO_TRAINS_AVAILABLE = "No trains available for the selected date";
    public static final String NO_DESTINATIONS_AVAILABLE = "No destinations available at the moment";
    public static final String NO_PARCEL_TYPES_AVAILABLE = "No parcel types available at the moment";
    
    // System errors
    public static final String SYSTEM_ERROR = "An unexpected error occurred. Please try again later";
    public static final String BOOKING_FAILED = "Failed to book the parcel. Please try again later";
    public static final String CALCULATION_FAILED = "Failed to calculate charges. Please try again later";
} 