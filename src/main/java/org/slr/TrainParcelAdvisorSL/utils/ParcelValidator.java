package org.slr.TrainParcelAdvisorSL.utils;

import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class ParcelValidator {

    private static final Pattern MOBILE_PATTERN = Pattern.compile("^(\\+94|0)?[0-9]{9,10}$");
    private static final Pattern NIC_PATTERN = Pattern.compile("^([0-9]{9}[vVxX]|[0-9]{12})$");

    private ParcelValidator() {
        throw new IllegalStateException("This is a utility class");
    }

    public static void validateWeight(Double weightInKg) {
        if (weightInKg == null || weightInKg <= 0) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_WEIGHT);
        }
        if (weightInKg > 50) {
            throw new ApiBadRequestException(ParcelErrorMessages.WEIGHT_EXCEEDS_LIMIT);
        }
    }

    public static void validateNumberOfParcels(Integer numberOfParcels) {
        if (numberOfParcels == null || numberOfParcels <= 0) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_PARCEL_COUNT);
        }
        if (numberOfParcels > 10) {
            throw new ApiBadRequestException(ParcelErrorMessages.PARCEL_COUNT_EXCEEDS_LIMIT);
        }
    }

    public static void validateMobileNumber(String mobile) {
        if (mobile == null || !MOBILE_PATTERN.matcher(mobile).matches()) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_MOBILE);
        }
    }

    public static void validateNic(String nic) {
        if (nic == null || !NIC_PATTERN.matcher(nic).matches()) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_NIC);
        }
    }

    public static void validateDeliveryDate(LocalDate date) {
        if (date == null) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_DATE);
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ApiBadRequestException(ParcelErrorMessages.DATE_IN_PAST);
        }
    }

    public static void validateSenderDetails(ParcelBookingRequest request) {
        if (request.getSenderName() == null || request.getSenderName().isBlank()) {
            throw new ApiBadRequestException(ParcelErrorMessages.SENDER_NAME_REQUIRED);
        }
    }

    public static void validateReceiverDetails(ParcelBookingRequest request) {
        if (request.getReceiverName() == null || request.getReceiverName().isBlank()) {
            throw new ApiBadRequestException(ParcelErrorMessages.RECEIVER_NAME_REQUIRED);
        }
    }
}
