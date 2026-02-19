package org.slrparcelwebbe.service.impl;

import org.slrparcelwebbe.entities.Destination;
import org.slrparcelwebbe.models.request.admin.StationRequest;
import org.slrparcelwebbe.models.response.admin.StationResponse;
import org.slrparcelwebbe.models.response.user.DestinationListResponse;
import org.slrparcelwebbe.repository.DestinationRepository;
import org.slrparcelwebbe.service.DestinationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class DestinationServiceImpl implements DestinationService {
    private final DestinationRepository destinationRepository;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    public DestinationServiceImpl(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DestinationListResponse> getDestinationList() {
        try {
            List<Destination> destinations = destinationRepository.findAll();
            return destinations.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving destination list: " + e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve destination list", e);
        }
    }

    @Override
    @Transactional
    public StationResponse addStation(StationRequest request) {
        try {
            // Check if station code already exists
            if (destinationRepository.findByCode(request.getCode()) != null) {
                throw new RuntimeException("Station code already exists");
            }

            Destination destination = Destination.builder()
                    .code(request.getCode())
                    .name(request.getName())
                    .distanceMultiplier(request.getDistanceMultiplier())
                    .description(request.getDescription())
                    .active(request.isActive())
                    .build();

            Destination savedDestination = destinationRepository.save(destination);
            return convertToStationResponse(savedDestination);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding station: " + e.getMessage(), e);
            throw new RuntimeException("Failed to add station", e);
        }
    }

    @Override
    @Transactional
    public StationResponse updateStation(Long id, StationRequest request) {
        try {
            Destination destination = destinationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Station not found"));

            // Check if new station code already exists (if changed)
            if (!destination.getCode().equals(request.getCode())) {
                if (destinationRepository.findByCode(request.getCode()) != null) {
                    throw new RuntimeException("Station code already exists");
                }
            }

            destination.setCode(request.getCode());
            destination.setName(request.getName());
            destination.setDistanceMultiplier(request.getDistanceMultiplier());
            destination.setDescription(request.getDescription());
            destination.setActive(request.isActive());

            Destination updatedDestination = destinationRepository.save(destination);
            return convertToStationResponse(updatedDestination);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating station: " + e.getMessage(), e);
            throw new RuntimeException("Failed to update station", e);
        }
    }

    @Override
    @Transactional
    public StationResponse changeStationStatus(Long id, boolean active) {
        try {
            Destination destination = destinationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Station not found"));

            destination.setActive(active);
            Destination updatedDestination = destinationRepository.save(destination);
            return convertToStationResponse(updatedDestination);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing station status: " + e.getMessage(), e);
            throw new RuntimeException("Failed to change station status", e);
        }
    }

    @Override
    @Transactional
    public void deleteStation(Long id) {
        try {
            Destination destination = destinationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Station not found"));
            destinationRepository.delete(destination);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting station: " + e.getMessage(), e);
            throw new RuntimeException("Failed to delete station", e);
        }
    }

    private DestinationListResponse convertToResponse(Destination destination) {
        return DestinationListResponse.builder()
                .id(destination.getId())
                .code(destination.getCode())
                .name(destination.getName())
                .distanceMultiplier(destination.getDistanceMultiplier())
                .description(destination.getDescription())
                .active(destination.isActive())
                .createdDateTime(destination.getCreatedDateTime())
                .updatedDateTime(destination.getUpdatedDateTime())
                .build();
    }

    private StationResponse convertToStationResponse(Destination destination) {
        return StationResponse.builder()
                .id(destination.getId())
                .code(destination.getCode())
                .name(destination.getName())
                .distanceMultiplier(destination.getDistanceMultiplier())
                .description(destination.getDescription())
                .active(destination.isActive())
                .createdDateTime(destination.getCreatedDateTime())
                .updatedDateTime(destination.getUpdatedDateTime())
                .build();
    }
} 