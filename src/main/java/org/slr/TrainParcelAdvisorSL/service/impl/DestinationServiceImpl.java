package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.entities.Destination;
import org.slr.TrainParcelAdvisorSL.exceptions.ResourceNotFoundException;
import org.slr.TrainParcelAdvisorSL.models.request.admin.StationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.StationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.DestinationListResponse;
import org.slr.TrainParcelAdvisorSL.repository.DestinationRepository;
import org.slr.TrainParcelAdvisorSL.service.DestinationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class DestinationServiceImpl implements DestinationService {

    private final DestinationRepository destinationRepository;

    @Override
    public List<DestinationListResponse> getDestinationList() {
        return destinationRepository.findByActiveTrue().stream()
                .map(d -> DestinationListResponse.builder()
                        .id(d.getId())
                        .code(d.getCode())
                        .name(d.getName())
                        .distanceMultiplier(d.getDistanceMultiplier())
                        .description(d.getDescription())
                        .active(d.isActive())
                        .createdDateTime(d.getCreatedDateTime())
                        .updatedDateTime(d.getUpdatedDateTime())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StationResponse addStation(StationRequest request) {
        Destination destination = new Destination();
        destination.setCode(request.getCode());
        destination.setName(request.getName());
        destination.setDistanceMultiplier(request.getDistanceMultiplier());
        destination.setDescription(request.getDescription());
        destination.setActive(request.isActive());
        Destination saved = destinationRepository.save(destination);
        return convertToStationResponse(saved);
    }

    @Override
    @Transactional
    public StationResponse updateStation(Long id, StationRequest request) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + id));
        destination.setCode(request.getCode());
        destination.setName(request.getName());
        destination.setDistanceMultiplier(request.getDistanceMultiplier());
        destination.setDescription(request.getDescription());
        destination.setActive(request.isActive());
        Destination saved = destinationRepository.save(destination);
        return convertToStationResponse(saved);
    }

    @Override
    @Transactional
    public StationResponse changeStationStatus(Long id, boolean active) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found with id: " + id));
        destination.setActive(active);
        Destination saved = destinationRepository.save(destination);
        return convertToStationResponse(saved);
    }

    @Override
    @Transactional
    public void deleteStation(Long id) {
        if (!destinationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Station not found with id: " + id);
        }
        destinationRepository.deleteById(id);
    }

    private StationResponse convertToStationResponse(Destination d) {
        return StationResponse.builder()
                .id(d.getId())
                .code(d.getCode())
                .name(d.getName())
                .distanceMultiplier(d.getDistanceMultiplier())
                .description(d.getDescription())
                .active(d.isActive())
                .createdDateTime(d.getCreatedDateTime())
                .updatedDateTime(d.getUpdatedDateTime())
                .build();
    }
}
