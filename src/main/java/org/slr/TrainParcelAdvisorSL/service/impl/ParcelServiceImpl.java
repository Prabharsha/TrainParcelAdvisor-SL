package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slr.TrainParcelAdvisorSL.dto.ParcelTrackingEventResponse;
import org.slr.TrainParcelAdvisorSL.entities.*;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.ParcelManagementResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelTrackingResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.ParcelTypeResponse;
import org.slr.TrainParcelAdvisorSL.repository.*;
import org.slr.TrainParcelAdvisorSL.repository.ParcelTrackingEventRepository;
import org.slr.TrainParcelAdvisorSL.service.EmailService;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.slr.TrainParcelAdvisorSL.service.QRCodeService;
import org.slr.TrainParcelAdvisorSL.utils.ParcelErrorMessages;
import org.slr.TrainParcelAdvisorSL.utils.ParcelValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class ParcelServiceImpl implements ParcelService {

    private final ParcelRepository parcelRepository;
    private final DestinationRepository destinationRepository;
    private final ParcelTypeRepository parcelTypeRepository;
    private final PriceConfigRepository priceConfigRepository;
    private final TrainRepository trainRepository;
    private final QRCodeService qrCodeService;
    private final EmailService emailService;
    private final ParcelTrackingEventRepository trackingEventRepository;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @Override
    public ParcelCalculationResponse calculateCharges(ParcelCalculationRequest request) {
        try {
            ParcelValidator.validateWeight(request.getWeightInKg());
            ParcelValidator.validateNumberOfParcels(request.getNumberOfParcels());

            Destination destination = destinationRepository.findByCode(request.getDestination());
            if (destination == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.DESTINATION_NOT_FOUND);
            }

            ParcelType parcelType = parcelTypeRepository.findByCode(request.getParcelType());
            if (parcelType == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.PARCEL_TYPE_NOT_FOUND);
            }

            List<PriceConfig> priceConfigs = priceConfigRepository.findByActiveTrue();
            if (priceConfigs.isEmpty()) {
                throw new ApiBadRequestException(ParcelErrorMessages.NO_ACTIVE_PRICE_CONFIG);
            }

            PriceConfig priceConfig = priceConfigs.get(0);
            double baseRate = priceConfig.getBaseRate() * request.getNumberOfParcels();
            double weightCharge = priceConfig.getPerKgRate() * request.getWeightInKg() * destination.getDistanceMultiplier();
            double typeCharge = baseRate * parcelType.getMultiplier();
            double total = baseRate + weightCharge + typeCharge;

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
            LOGGER.log(Level.SEVERE, "Error calculating charges: " + e.getMessage(), e);
            throw new RuntimeException(ParcelErrorMessages.CALCULATION_FAILED, e);
        }
    }

    @Override
    @Transactional
    public String bookParcel(ParcelBookingRequest request) {
        try {
            ParcelValidator.validateWeight(request.getWeightInKg());
            ParcelValidator.validateNumberOfParcels(request.getNumberOfParcels());
            ParcelValidator.validateMobileNumber(request.getSenderMobile());
            ParcelValidator.validateNic(request.getSenderNic());
            ParcelValidator.validateDeliveryDate(request.getDate());
            ParcelValidator.validateSenderDetails(request);
            ParcelValidator.validateReceiverDetails(request);

            Destination destination = destinationRepository.findByCode(request.getDestination());
            if (destination == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.DESTINATION_NOT_FOUND);
            }

            Train train = trainRepository.findByTrainNumber(request.getTrainNumber());
            if (train == null) {
                throw new ApiBadRequestException(ParcelErrorMessages.TRAIN_NOT_FOUND);
            }

            ParcelCalculationRequest calcRequest = ParcelCalculationRequest.builder()
                    .destination(request.getDestination())
                    .parcelType(request.getParcelType())
                    .numberOfParcels(request.getNumberOfParcels())
                    .weightInKg(request.getWeightInKg())
                    .build();

            ParcelCalculationResponse charges = calculateCharges(calcRequest);

            String trackingNumber = "TPA" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            Parcel parcel = Parcel.builder()
                    .trackingNumber(trackingNumber)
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
                    .build();

            parcelRepository.save(parcel);

            String qrContent = qrCodeService.generateParcelQRCodeContent(trackingNumber);
            BufferedImage qrCodeImage = qrCodeService.generateQRCode(qrContent, 200, 200);

            try {
                emailService.sendBookingConfirmation(
                        trackingNumber, request.getSenderEmail(), request.getReceiverEmail(),
                        request.getSenderName(), request.getReceiverName(), request.getTrainNumber(),
                        request.getStartingDestination(), request.getDestination(),
                        charges.getTotal(), qrCodeImage);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to send booking email: " + e.getMessage());
            }
            log.info("Parcel booked successfully with tracking number: {}", trackingNumber);
            return trackingNumber;
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error booking parcel: " + e.getMessage(), e);
            throw new RuntimeException(ParcelErrorMessages.BOOKING_FAILED, e);
        }
    }

    @Override
    public List<ParcelTypeResponse> getParcelTypeDetails() {
        List<ParcelType> parcelTypes = parcelTypeRepository.findByActiveTrue();
        return parcelTypes.stream()
                .map(pt -> ParcelTypeResponse.builder()
                        .id(pt.getId())
                        .code(pt.getCode())
                        .name(pt.getName())
                        .multiplier(pt.getMultiplier())
                        .description(pt.getDescription())
                        .active(pt.isActive())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public ParcelTrackingResponse trackParcel(String trackingNumber) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ApiBadRequestException(ParcelErrorMessages.TRACKING_NUMBER_NOT_FOUND));
        return convertToTrackingResponse(parcel);
    }

    @Override
    public List<ParcelTrackingResponse> getParcelsBySenderNic(String senderNic) {
        List<Parcel> parcels = parcelRepository.findBySenderNicOrderByCreatedDateTimeDesc(senderNic);
        return parcels.stream()
                .map(this::convertToTrackingResponse)
                .collect(Collectors.toList());
    }

    private ParcelTrackingResponse convertToTrackingResponse(Parcel parcel) {
        final ParcelTrackingResponse response = ParcelTrackingResponse.builder()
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

        log.info("Converted parcel Response for tracking number {}: {}", parcel.getTrackingNumber(), response);
        return  response;
    }

    @Override
    public ParcelManagementResponse getAllParcels(String search, ParcelStatus status, LocalDate deliveryDate) {
        String searchTerm = (search != null && !search.isBlank()) ? search.trim() : null;
        List<Parcel> parcels = parcelRepository.findAllWithFilters(status, deliveryDate, searchTerm);

        long totalParcels = parcelRepository.count();
        long pending = parcelRepository.countByStatus(ParcelStatus.PENDING);
        long inTransit = parcelRepository.countByStatus(ParcelStatus.IN_TRANSIT);
        long delivered = parcelRepository.countByStatus(ParcelStatus.DELIVERED);

        ParcelManagementResponse.Stats stats = ParcelManagementResponse.Stats.builder()
                .totalParcels(totalParcels)
                .pending(pending)
                .inTransit(inTransit)
                .delivered(delivered)
                .build();

        List<ParcelManagementResponse.ParcelListItem> items = parcels.stream()
                .map(p -> ParcelManagementResponse.ParcelListItem.builder()
                        .id(p.getId())
                        .trackingNumber(p.getTrackingNumber())
                        .senderName(p.getSenderName())
                        .senderNic(p.getSenderNic())
                        .senderMobile(p.getSenderMobile())
                        .receiverName(p.getReceiverName())
                        .startingDestination(p.getStartingDestination())
                        .destination(p.getDestination())
                        .weightInKg(p.getWeightInKg())
                        .deliveryDate(p.getDeliveryDate())
                        .totalCharge(p.getTotalCharge())
                        .trainNumber(p.getTrainNumber())
                        .numberOfParcels(p.getNumberOfParcels())
                        .parcelType(p.getParcelType())
                        .status(p.getStatus())
                        .statusUpdatedAt(p.getStatusUpdatedAt())
                        .statusUpdatedBy(p.getStatusUpdatedBy())
                        .remarks(p.getRemarks())
                        .createdDateTime(p.getCreatedDateTime())
                        .build())
                .collect(Collectors.toList());

        return ParcelManagementResponse.builder()
                .stats(stats)
                .parcels(items)
                .totalCount(items.size())
                .build();
    }

    @Override
    @Transactional
    public void updateParcelStatus(String trackingNumber, ParcelStatus newStatus, String updatedBy, String remarks) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ApiBadRequestException(ParcelErrorMessages.TRACKING_NUMBER_NOT_FOUND));
        parcel.setStatus(newStatus);
        parcel.setStatusUpdatedAt(LocalDateTime.now());
        parcel.setStatusUpdatedBy(updatedBy);
        if (remarks != null && !remarks.isBlank()) {
            parcel.setRemarks(remarks);
        }
        parcelRepository.save(parcel);
        log.info("Parcel {} status updated to {} by {}", trackingNumber, newStatus, updatedBy);
    }

    @Override
    public List<ParcelTrackingEventResponse> getTrackingEvents(String trackingNumber) {
        return trackingEventRepository.findByTrackingNumberOrderByEventTimestampAsc(trackingNumber)
                .stream()
                .map(event -> ParcelTrackingEventResponse.builder()
                        .id(event.getId())
                        .trackingNumber(event.getTrackingNumber())
                        .previousStatus(event.getPreviousStatus())
                        .newStatus(event.getNewStatus())
                        .stationCode(event.getStationCode())
                        .stationName(event.getStationName())
                        .updatedBy(event.getUpdatedBy())
                        .remarks(event.getRemarks())
                        .eventTimestamp(event.getEventTimestamp())
                        .scanMethod(event.getScanMethod())
                        .build())
                .collect(Collectors.toList());
    }
}
