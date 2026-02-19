package org.slrparcelwebbe.utils;

import org.slrparcelwebbe.exceptions.ApiBadRequestException;
import org.slrparcelwebbe.models.request.parcel.ParcelBookingRequest;
import org.slrparcelwebbe.models.request.parcel.ParcelCalculationRequest;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class ParcelValidator {
    private static final double MIN_WEIGHT = 0.1;
    private static final double MAX_WEIGHT = 50.0;
    private static final int MIN_PARCELS = 1;
    private static final int MAX_PARCELS = 10;
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[+]94[0-9]{9}$");
    private static final Pattern NIC_PATTERN = Pattern.compile("^\\d{9}[vVxX]|\\d{12}$");

    public static void validateCalculationRequest(ParcelCalculationRequest request) {
        validateWeight(request.getWeightInKg());
        validateParcelCount(request.getNumberOfParcels());
    }

    public static void validateBookingRequest(ParcelBookingRequest request) {
        validateCalculationRequest(new ParcelCalculationRequest(
                request.getDestination(),
                request.getParcelType(),
                request.getNumberOfParcels(),
                request.getWeightInKg()
        ));
        
        validateMobileNumber(request.getSenderMobile());
        validateNIC(request.getSenderNic());
        validateDeliveryDate(request.getDate());
        validateSenderReceiver(request.getSenderNic(), request.getReceiverName());
    }

    private static void validateWeight(double weight) {
        if (weight < MIN_WEIGHT || weight > MAX_WEIGHT) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_WEIGHT);
        }
    }

    private static void validateParcelCount(int count) {
        if (count < MIN_PARCELS || count > MAX_PARCELS) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_PARCEL_COUNT);
        }
    }

    private static void validateMobileNumber(String mobile) {
        if (!MOBILE_PATTERN.matcher(mobile).matches()) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_MOBILE);
        }
    }

    private static void validateNIC(String nic) {
        if (!NIC_PATTERN.matcher(nic).matches()) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_NIC);
        }
    }

    private static void validateDeliveryDate(LocalDate date) {
        if (date == null || date.isBefore(LocalDate.now().plusDays(1))) {
            throw new ApiBadRequestException(ParcelErrorMessages.INVALID_DELIVERY_DATE);
        }
    }

    private static void validateSenderReceiver(String senderNic, String receiverName) {
        if (senderNic.equalsIgnoreCase(receiverName)) {
            throw new ApiBadRequestException(ParcelErrorMessages.SENDER_RECEIVER_SAME);
        }
    }
} 