package org.slrparcelwebbe.service.impl;

import lombok.AllArgsConstructor;
import org.slrparcelwebbe.entities.*;
import org.slrparcelwebbe.enums.ParcelStatus;
import org.slrparcelwebbe.exceptions.ApiBadRequestException;
import org.slrparcelwebbe.models.request.parcel.ParcelBookingRequest;
import org.slrparcelwebbe.models.request.parcel.ParcelCalculationRequest;
import org.slrparcelwebbe.models.response.parcel.ParcelCalculationResponse;
import org.slrparcelwebbe.models.response.parcel.ParcelTrackingResponse;
import org.slrparcelwebbe.models.response.user.ParcelTypeResponse;
import org.slrparcelwebbe.repository.*;
import org.slrparcelwebbe.service.EmailService;
import org.slrparcelwebbe.service.ParcelService;
import org.slrparcelwebbe.service.QRCodeService;
import org.slrparcelwebbe.utils.ParcelErrorMessages;
import org.slrparcelwebbe.utils.ParcelValidator;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ParcelServiceImpl implements ParcelService {

    private final ParcelRepository parcelRepository;
    private final DestinationRepository destinationRepository;
    private final ParcelTypeRepository parcelTypeRepository;
    private final TrainRepository trainRepository;
    private final PriceConfigRepository priceConfigRepository;
    private final EmailService emailService;
    private final QRCodeService qrCodeService;

    @Override
    public ParcelCalculationResponse calculateCharges(ParcelCalculationRequest request) {
        try {
            // Validate request
            ParcelValidator.validateCalculationRequest(request);

            // Validate and get destination
            Destination destination = destinationRepository.findByCode(request.getDestination().toUpperCase());
            if (destination == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.INVALID_DESTINATION);
            }
            if (!destination.isActive()) {
                throw new ApiBadRequestException(ParcelErrorMessages.DESTINATION_INACTIVE);
            }

            // Validate and get parcel type
            ParcelType parcelType = parcelTypeRepository.findByCode(request.getParcelType().toUpperCase());
            if (parcelType == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.INVALID_PARCEL_TYPE);
            }
            if (!parcelType.isActive()) {
                throw new ApiBadRequestException(ParcelErrorMessages.PARCEL_TYPE_INACTIVE);
            }

            // Get price configuration
            PriceConfig priceConfig = priceConfigRepository.findByCode("DEFAULT");
            if (priceConfig == null || !priceConfig.isActive()) {
                throw new ApiBadRequestException(ParcelErrorMessages.PRICING_ERROR);
            }

            // Calculate charges
            double baseRate = priceConfig.getBaseRate() * request.getNumberOfParcels();
            double weightCharge = request.getWeightInKg() * priceConfig.getPerKgRate();
            double distanceCharge = baseRate * (destination.getDistanceMultiplier() - 1);
            double typeCharge = baseRate * (parcelType.getMultiplier() - 1);
            double total = baseRate + weightCharge + distanceCharge + typeCharge;

            return ParcelCalculationResponse.builder()
                    .baseRate(baseRate)
                    .weightCharge(weightCharge)
                    .typeCharge(typeCharge)
                    .total(total)
                    .currency("LKR")
                    .build();
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiBadRequestException(ParcelErrorMessages.CALCULATION_FAILED);
        }
    }

    @Override
    public String bookParcel(ParcelBookingRequest request) {
        try {
            // Validate request
            ParcelValidator.validateBookingRequest(request);

            // Validate starting destination
            Destination startDestination = destinationRepository.findByCode(request.getStartingDestination().toUpperCase());
            if (startDestination == null || !startDestination.isActive()) {
                throw new ApiBadRequestException("Starting destination is not available or inactive");
            }

            // Validate destination
            Destination destination = destinationRepository.findByCode(request.getDestination().toUpperCase());
            if (destination == null || !destination.isActive()) {
                throw new ApiBadRequestException(ParcelErrorMessages.DESTINATION_INACTIVE);
            }

            // Validate parcel type
            ParcelType parcelType = parcelTypeRepository.findByCode(request.getParcelType().toUpperCase());
            if (parcelType == null || !parcelType.isActive()) {
                throw new ApiBadRequestException(ParcelErrorMessages.PARCEL_TYPE_INACTIVE);
            }

            // Validate train
            Train train = trainRepository.findByTrainNumber(request.getTrainNumber());
            if (train == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.INVALID_TRAIN);
            }
            if (!train.isActive()) {
                throw new ApiBadRequestException(ParcelErrorMessages.TRAIN_INACTIVE);
            }

            // Calculate charges
            ParcelCalculationResponse charges = calculateCharges(new ParcelCalculationRequest(
                    request.getDestination(),
                    request.getParcelType(),
                    request.getNumberOfParcels(),
                    request.getWeightInKg()
            ));

            // Create and save parcel
            Parcel parcel = Parcel.builder()
                    .trackingNumber(generateTrackingNumber())
                    .senderName(request.getSenderName())
                    .senderAddress(request.getSenderAddress())
                    .senderNic(request.getSenderNic())
                    .senderMobile(request.getSenderMobile())
                    .senderEmail(request.getSenderEmail())
                    .startingDestination(request.getStartingDestination())
                    .destination(request.getDestination())
                    .receiverName(request.getReceiverName())
                    .receiverAddress(request.getReceiverAddress())
                    .receiverEmail(request.getReceiverEmail())
                    .parcelType(request.getParcelType())
                    .numberOfParcels(request.getNumberOfParcels())
                    .deliveryDate(request.getDate())
                    .weightInKg(request.getWeightInKg())
                    .trainNumber(request.getTrainNumber())
                    .totalCharge(charges.getTotal())
                    .status(ParcelStatus.PENDING)
                    .statusUpdatedAt(LocalDateTime.now())
                    .statusUpdatedBy("SYSTEM")
                    .build();

            parcelRepository.save(parcel);

            // Generate QR code content
            String qrCodeContent = generateQRCodeContent(parcel);
            BufferedImage qrCodeImage = qrCodeService.generateQRCode(qrCodeContent, 200, 200);

            // Send confirmation emails
            emailService.sendBookingConfirmation(
                    parcel.getTrackingNumber(),
                    parcel.getSenderEmail(),
                    parcel.getReceiverEmail(),
                    parcel.getSenderName(),
                    parcel.getReceiverName(),
                    parcel.getTrainNumber(),
                    parcel.getStartingDestination(),
                    parcel.getDestination(),
                    parcel.getTotalCharge(),
                    qrCodeImage
            );

            return parcel.getTrackingNumber();
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiBadRequestException(ParcelErrorMessages.BOOKING_FAILED);
        }
    }

    @Override
    public ParcelTrackingResponse trackParcel(String trackingNumber) {
        try {
            if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
                throw new ApiBadRequestException(ParcelErrorMessages.INVALID_TRACKING_NUMBER);
            }

            Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                    .orElseThrow(() -> new ApiBadRequestException(ParcelErrorMessages.PARCEL_NOT_FOUND));

            return convertToTrackingResponse(parcel);
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiBadRequestException(ParcelErrorMessages.SYSTEM_ERROR);
        }
    }

    @Override
    public List<ParcelTypeResponse> getParcelTypeDetails() {
        List<ParcelType> types = parcelTypeRepository.findByActiveTrue();
        if (types.isEmpty()) {
            throw new ApiBadRequestException(ParcelErrorMessages.NO_PARCEL_TYPES_AVAILABLE);
        }
        return types.stream()
                .map(type -> ParcelTypeResponse.builder()
                        .code(type.getCode())
                        .name(type.getName())
                        .multiplier(type.getMultiplier())
                        .description(type.getDescription())
                        .active(type.isActive())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<ParcelTrackingResponse> getParcelsBySenderNic(String senderNic) {
        try {
            if (senderNic == null || senderNic.trim().isEmpty()) {
                throw new ApiBadRequestException("Sender NIC is required");
            }

            List<Parcel> parcels = parcelRepository.findBySenderNicOrderByCreatedDateTimeDesc(senderNic);
            return parcels.stream()
                    .map(this::convertToTrackingResponse)
                    .collect(Collectors.toList());
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiBadRequestException(ParcelErrorMessages.SYSTEM_ERROR);
        }
    }

    private String generateTrackingNumber() {
        return "SLR" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ParcelTrackingResponse convertToTrackingResponse(Parcel parcel) {
        return ParcelTrackingResponse.builder()
                .trackingNumber(parcel.getTrackingNumber())
                .senderName(parcel.getSenderName())
                .senderMobile(parcel.getSenderMobile())
                .senderEmail(parcel.getSenderEmail())
                .startingDestination(parcel.getStartingDestination())
                .destination(parcel.getDestination())
                .receiverName(parcel.getReceiverName())
                .receiverEmail(parcel.getReceiverEmail())
                .parcelType(parcel.getParcelType())
                .numberOfParcels(parcel.getNumberOfParcels())
                .deliveryDate(parcel.getDeliveryDate())
                .weightInKg(parcel.getWeightInKg())
                .trainNumber(parcel.getTrainNumber())
                .totalCharge(parcel.getTotalCharge())
                .status(parcel.getStatus())
                .statusUpdatedAt(parcel.getStatusUpdatedAt())
                .statusUpdatedBy(parcel.getStatusUpdatedBy())
                .remarks(parcel.getRemarks())
                .build();
    }

    private String generateQRCodeContent(Parcel parcel) {
        return String.format(
            "SLR Parcel Tracking\n\n" +
            "Tracking Number: %s\n" +
            "Status: %s\n" +
            "From: %s\n" +
            "To: %s\n" +
            "Train: %s\n" +
            "Date: %s\n" +
            "Sender: %s\n" +
            "Receiver: %s\n" +
            "Weight: %.2f kg\n" +
            "Parcels: %d\n" +
            "Charge: LKR %.2f",
            parcel.getTrackingNumber(),
            parcel.getStatus(),
            parcel.getStartingDestination(),
            parcel.getDestination(),
            parcel.getTrainNumber(),
            parcel.getDeliveryDate(),
            parcel.getSenderName(),
            parcel.getReceiverName(),
            parcel.getWeightInKg(),
            parcel.getNumberOfParcels(),
            parcel.getTotalCharge()
        );
    }
} 