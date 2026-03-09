package org.slr.TrainParcelAdvisorSL.utils;

public class TicketErrorMessages {

    private TicketErrorMessages() {
        throw new IllegalStateException("This is a utility class");
    }

    public static final String INVALID_NIC = "Invalid NIC format";
    public static final String INVALID_MOBILE = "Invalid mobile number format";
    public static final String INVALID_DATE = "Travel date is required";
    public static final String DATE_IN_PAST = "Travel date must be in the future";
    public static final String PASSENGER_NAME_REQUIRED = "Passenger name is required";
    public static final String INVALID_PASSENGER_COUNT = "Number of passengers must be at least 1";
    public static final String PASSENGER_COUNT_EXCEEDS_LIMIT = "Maximum 10 passengers per booking";
    public static final String ORIGIN_STATION_NOT_FOUND = "Origin station not found";
    public static final String DESTINATION_STATION_NOT_FOUND = "Destination station not found";
    public static final String TRAIN_NOT_FOUND = "Train not found";
    public static final String SAME_STATION = "Origin and destination stations must be different";
    public static final String BOOKING_NOT_FOUND = "Booking not found";
    public static final String BOOKING_REFERENCE_NOT_FOUND = "No booking found with this reference";
    public static final String BOOKING_FAILED = "Failed to book ticket. Please try again later";
    public static final String CALCULATION_FAILED = "Failed to calculate fare. Please try again later";
    public static final String NO_ACTIVE_PRICE_CONFIG = "No active price configuration found";
}
