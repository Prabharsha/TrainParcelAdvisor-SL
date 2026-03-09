package org.slr.TrainParcelAdvisorSL.utils;

import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class TicketValidator {

    private static final Pattern MOBILE_PATTERN = Pattern.compile("^(\\+94|0)?[0-9]{9,10}$");
    private static final Pattern NIC_PATTERN = Pattern.compile("^([0-9]{9}[vVxX]|[0-9]{12})$");

    private TicketValidator() {
        throw new IllegalStateException("This is a utility class");
    }

    public static void validatePassengerName(String name) {
        if (name == null || name.isBlank()) {
            throw new ApiBadRequestException(TicketErrorMessages.PASSENGER_NAME_REQUIRED);
        }
    }

    public static void validateNic(String nic) {
        if (nic == null || !NIC_PATTERN.matcher(nic).matches()) {
            throw new ApiBadRequestException(TicketErrorMessages.INVALID_NIC);
        }
    }

    public static void validateMobile(String mobile) {
        if (mobile == null || !MOBILE_PATTERN.matcher(mobile).matches()) {
            throw new ApiBadRequestException(TicketErrorMessages.INVALID_MOBILE);
        }
    }

    public static void validateTravelDate(LocalDate date) {
        if (date == null) {
            throw new ApiBadRequestException(TicketErrorMessages.INVALID_DATE);
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ApiBadRequestException(TicketErrorMessages.DATE_IN_PAST);
        }
    }

    public static void validateNumberOfPassengers(Integer count) {
        if (count == null || count < 1) {
            throw new ApiBadRequestException(TicketErrorMessages.INVALID_PASSENGER_COUNT);
        }
        if (count > 10) {
            throw new ApiBadRequestException(TicketErrorMessages.PASSENGER_COUNT_EXCEEDS_LIMIT);
        }
    }

    public static void validateStations(String origin, String destination) {
        if (origin != null && origin.equalsIgnoreCase(destination)) {
            throw new ApiBadRequestException(TicketErrorMessages.SAME_STATION);
        }
    }
}
