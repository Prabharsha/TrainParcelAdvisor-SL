package org.slrparcelwebbe.service.impl;

import lombok.RequiredArgsConstructor;
import org.slrparcelwebbe.dto.StationMasterDashboardResponse;
import org.slrparcelwebbe.dto.StationParcelResponse;
import org.slrparcelwebbe.dto.UpdateParcelRequest;
import org.slrparcelwebbe.entities.Destination;
import org.slrparcelwebbe.entities.Parcel;
import org.slrparcelwebbe.enums.ParcelStatus;
import org.slrparcelwebbe.exceptions.ApiBadRequestException;
import org.slrparcelwebbe.repository.DestinationRepository;
import org.slrparcelwebbe.repository.ParcelRepository;
import org.slrparcelwebbe.repository.UserRepository;
import org.slrparcelwebbe.service.EmailService;
import org.slrparcelwebbe.service.StationMasterDashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StationMasterDashboardServiceImpl implements StationMasterDashboardService {

    private final ParcelRepository parcelRepository;
    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;
    private final EmailService emailService;

    @Override
    public StationMasterDashboardResponse getDashboardData(String stationCode) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // Get station name from destination
        Destination destination = destinationRepository.findByCode(stationCode);
        if (destination == null) {
            throw new ApiBadRequestException("Invalid station code: " + stationCode);
        }
        String stationName = destination.getName();

        long totalParcels = parcelRepository.countByDestination(stationCode);
        long todaysBookings = parcelRepository.countByDestinationAndCreatedDateTimeBetween(
            stationCode, startOfDay, endOfDay);
        long todaysDeliveries = parcelRepository.countByDestinationAndStatusAndUpdatedDateTimeBetween(
            stationCode, ParcelStatus.DELIVERED, startOfDay, endOfDay);
        BigDecimal todaysRevenue = parcelRepository.sumPriceByDestinationAndCreatedDateTimeBetween(
            stationCode, startOfDay, endOfDay);

        return StationMasterDashboardResponse.builder()
            .stationCode(stationCode)
            .stationName(stationName)
            .totalParcels(totalParcels)
            .todaysBookings(todaysBookings)
            .todaysDeliveries(todaysDeliveries)
            .todaysRevenue(todaysRevenue != null ? todaysRevenue : BigDecimal.ZERO)
            .build();
    }

    @Override
    public List<StationParcelResponse> getLatestParcels(String stationCode) {
        // Validate station code
        Destination destination = destinationRepository.findByCode(stationCode);
        if (destination == null) {
            throw new ApiBadRequestException("Invalid station code: " + stationCode);
        }

        // Get latest parcels where station code is the starting destination and status is PENDING
        List<Parcel> parcels = parcelRepository.findLatestParcelsByStation(
            stationCode, 
            PageRequest.of(0, 10000)
        );

        // Convert to response DTO
        return parcels.stream()
            .map(this::convertToStationParcelResponse)
            .collect(Collectors.toList());
    }

    @Override
    public StationParcelResponse updateParcel(String trackingNumber, UpdateParcelRequest request) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Parcel not found"));

        // Store old status for comparison
        ParcelStatus oldStatus = parcel.getStatus();
        
        // Update parcel details
        parcel.setStatus(request.getStatus());
        parcel.setTotalCharge(request.getTotalCharge());
        parcel.setRemarks(request.getRemarks());
        parcel.setStatusUpdatedAt(LocalDateTime.now());
        parcel.setStatusUpdatedBy("STATION_MASTER");

        Parcel updatedParcel = parcelRepository.save(parcel);

        // Send email notification if status has changed
        if (!oldStatus.equals(request.getStatus())) {
            emailService.sendStatusUpdateNotification(
                updatedParcel.getTrackingNumber(),
                updatedParcel.getSenderEmail(),
                updatedParcel.getReceiverEmail(),
                updatedParcel.getSenderName(),
                updatedParcel.getReceiverName(),
                request.getStatus().toString(),
                request.getRemarks()
            );
        }

        return convertToResponse(updatedParcel);
    }

    @Override
    public List<StationParcelResponse> getParcelsByDestination(String stationCode) {
        // Find destination by station code
        Destination destination = destinationRepository.findByCode(stationCode);
        if (destination == null) {
            throw new ApiBadRequestException("Invalid station code");
        }

        // Get all parcels where the destination matches the requested station code
        List<Parcel> parcels = parcelRepository.findByDestination(stationCode);

        // Convert to response DTOs
        return parcels.stream()
                .map(this::convertToStationParcelResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<StationParcelResponse> getOutgoingParcels(String stationCode) {
        // Find destination by station code
        Destination destination = destinationRepository.findByCode(stationCode);
        if (destination == null) {
            throw new ApiBadRequestException("Invalid station code");
        }

        // Get all pending parcels where the starting destination matches the requested station code
        List<Parcel> parcels = parcelRepository.findPendingParcelsByStartingDestination(stationCode);

        // Convert to response DTOs
        return parcels.stream()
                .map(this::convertToStationParcelResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<StationParcelResponse> getAllParcelsByStation(String stationCode) {
        // Find destination by station code
        Destination destination = destinationRepository.findByCode(stationCode);
        if (destination == null) {
            throw new ApiBadRequestException("Invalid station code");
        }

        // Get all parcels where the station code matches either destination or starting destination
        List<Parcel> parcels = parcelRepository.findAllParcelsByStation(stationCode);

        // Convert to response DTOs
        return parcels.stream()
                .map(this::convertToStationParcelResponse)
                .collect(Collectors.toList());
    }

    private StationParcelResponse convertToStationParcelResponse(Parcel parcel) {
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

    private StationParcelResponse convertToResponse(Parcel parcel) {
        return StationParcelResponse.builder()
                .trackingNumber(parcel.getTrackingNumber())
                .senderName(parcel.getSenderName())
                .receiverName(parcel.getReceiverName())
                .status(parcel.getStatus())
                .totalCharge(parcel.getTotalCharge())
                .remarks(parcel.getRemarks())
                .build();
    }
} 