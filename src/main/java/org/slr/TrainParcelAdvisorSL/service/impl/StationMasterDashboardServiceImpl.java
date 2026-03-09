package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slr.TrainParcelAdvisorSL.dto.*;
import org.slr.TrainParcelAdvisorSL.entities.Destination;
import org.slr.TrainParcelAdvisorSL.entities.Parcel;
import org.slr.TrainParcelAdvisorSL.entities.ParcelTrackingEvent;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.exceptions.ResourceNotFoundException;
import org.slr.TrainParcelAdvisorSL.repository.DestinationRepository;
import org.slr.TrainParcelAdvisorSL.repository.ParcelRepository;
import org.slr.TrainParcelAdvisorSL.repository.ParcelTrackingEventRepository;
import org.slr.TrainParcelAdvisorSL.service.EmailService;
import org.slr.TrainParcelAdvisorSL.service.StationMasterDashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class StationMasterDashboardServiceImpl implements StationMasterDashboardService {

    private final ParcelRepository parcelRepository;
    private final DestinationRepository destinationRepository;
    private final EmailService emailService;
    private final ParcelTrackingEventRepository trackingEventRepository;

    @Override
    public StationMasterDashboardResponse getDashboardData(String stationCode) {
        Destination station = destinationRepository.findByCode(stationCode);
        String stationName = station != null ? station.getName() : stationCode;

        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.now().with(LocalTime.MAX);

        long totalParcels = parcelRepository.countByDestination(stationCode);
        long todaysBookings = parcelRepository.countByDestinationAndCreatedDateTimeBetween(
                stationCode, startOfDay, endOfDay);
        long todaysDeliveries = parcelRepository.countByDestinationAndStatusAndUpdatedDateTimeBetween(
                stationCode, ParcelStatus.DELIVERED, startOfDay, endOfDay);

        return StationMasterDashboardResponse.builder()
                .stationCode(stationCode)
                .stationName(stationName)
                .totalParcels(totalParcels)
                .todaysBookings(todaysBookings)
                .todaysDeliveries(todaysDeliveries)
                .todaysRevenue(parcelRepository.sumPriceByDestinationAndCreatedDateTimeBetween(
                        stationCode, startOfDay, endOfDay))
                .build();
    }

    @Override
    public List<StationParcelResponse> getLatestParcels(String stationCode) {
        return parcelRepository.findLatestParcelsByStation(stationCode, PageRequest.of(0, 20))
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StationParcelResponse updateParcel(String trackingNumber, UpdateParcelRequest request) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel not found: " + trackingNumber));

        ParcelStatus previousStatus = parcel.getStatus();

        if (request.getStatus() != null) {
            parcel.setStatus(request.getStatus());
            parcel.setStatusUpdatedAt(LocalDateTime.now());
        }
        if (request.getTotalCharge() != null) {
            parcel.setTotalCharge(request.getTotalCharge());
        }
        if (request.getRemarks() != null) {
            parcel.setRemarks(request.getRemarks());
        }

        Parcel saved = parcelRepository.save(parcel);

        // Record tracking event for manual status updates
        if (request.getStatus() != null && !request.getStatus().equals(previousStatus)) {
            Destination station = destinationRepository.findByCode(parcel.getDestination());
            String stationName = station != null ? station.getName() : parcel.getDestination();
            recordTrackingEvent(trackingNumber, previousStatus, request.getStatus(),
                    parcel.getDestination(), stationName,
                    parcel.getStatusUpdatedBy() != null ? parcel.getStatusUpdatedBy() : "STATION_MASTER",
                    request.getRemarks(), "MANUAL");
        }

        // Send status update email
        try {
            emailService.sendStatusUpdateNotification(
                    trackingNumber, parcel.getSenderEmail(), parcel.getReceiverEmail(),
                    parcel.getSenderName(), parcel.getReceiverName(),
                    parcel.getStatus().name(), parcel.getRemarks());
        } catch (Exception e) {
            log.warn("Failed to send status update email for parcel {}: {}", trackingNumber, e.getMessage());
        }

        return convertToResponse(saved);
    }

    @Override
    public StationParcelResponse scanAndLookupParcel(String trackingNumber) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel not found for tracking number: " + trackingNumber));
        log.info("QR scan lookup for parcel: {}", trackingNumber);
        return convertToResponse(parcel);
    }

    @Override
    @Transactional
    public StationParcelResponse scanAndUpdateParcel(String trackingNumber, QrScanUpdateRequest request) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel not found: " + trackingNumber));

        ParcelStatus previousStatus = parcel.getStatus();

        if (request.getStatus() != null) {
            parcel.setStatus(request.getStatus());
            parcel.setStatusUpdatedAt(LocalDateTime.now());
            parcel.setStatusUpdatedBy(request.getUpdatedBy());
        }
        if (request.getRemarks() != null) {
            parcel.setRemarks(request.getRemarks());
        }

        Parcel saved = parcelRepository.save(parcel);

        // Resolve station name from station code
        String stationCode = request.getStationCode() != null ? request.getStationCode() : parcel.getDestination();
        Destination station = destinationRepository.findByCode(stationCode);
        String stationName = station != null ? station.getName() : stationCode;

        // Record tracking event
        recordTrackingEvent(trackingNumber, previousStatus, request.getStatus(),
                stationCode, stationName,
                request.getUpdatedBy() != null ? request.getUpdatedBy() : "STATION_MASTER",
                request.getRemarks(),
                request.getScanMethod() != null ? request.getScanMethod() : "QR_SCAN");

        // Send status update email
        try {
            emailService.sendStatusUpdateNotification(
                    trackingNumber, parcel.getSenderEmail(), parcel.getReceiverEmail(),
                    parcel.getSenderName(), parcel.getReceiverName(),
                    parcel.getStatus().name(), parcel.getRemarks());
        } catch (Exception e) {
            log.warn("Failed to send status update email for parcel {}: {}", trackingNumber, e.getMessage());
        }

        log.info("Parcel {} updated via {} scan. Status: {} -> {}", trackingNumber,
                request.getScanMethod(), previousStatus, request.getStatus());
        return convertToResponse(saved);
    }

    private void recordTrackingEvent(String trackingNumber, ParcelStatus previousStatus,
                                      ParcelStatus newStatus, String stationCode, String stationName,
                                      String updatedBy, String remarks, String scanMethod) {
        try {
            ParcelTrackingEvent event = ParcelTrackingEvent.builder()
                    .trackingNumber(trackingNumber)
                    .previousStatus(previousStatus)
                    .newStatus(newStatus)
                    .stationCode(stationCode)
                    .stationName(stationName)
                    .updatedBy(updatedBy)
                    .remarks(remarks)
                    .eventTimestamp(LocalDateTime.now())
                    .scanMethod(scanMethod)
                    .build();
            trackingEventRepository.save(event);
            log.debug("Tracking event recorded for parcel {} at station {}", trackingNumber, stationCode);
        } catch (Exception e) {
            log.error("Failed to record tracking event for parcel {}: {}", trackingNumber, e.getMessage());
        }
    }

    @Override
    public List<StationParcelResponse> getParcelsByDestination(String stationCode) {
        return parcelRepository.findByDestination(stationCode).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<StationParcelResponse> getOutgoingParcels(String stationCode) {
        return parcelRepository.findByStartingDestination(stationCode).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<StationParcelResponse> getAllParcelsByStation(String stationCode) {
        return parcelRepository.findAllParcelsByStation(stationCode).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private StationParcelResponse convertToResponse(Parcel parcel) {
        return StationParcelResponse.builder()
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
                .createdDateTime(parcel.getCreatedDateTime())
                .build();
    }
}
