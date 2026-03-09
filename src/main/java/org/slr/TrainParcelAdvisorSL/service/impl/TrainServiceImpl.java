package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.entities.Train;
import org.slr.TrainParcelAdvisorSL.exceptions.ResourceNotFoundException;
import org.slr.TrainParcelAdvisorSL.models.request.admin.TrainRequest;
import org.slr.TrainParcelAdvisorSL.models.response.user.TrainListResponse;
import org.slr.TrainParcelAdvisorSL.repository.TrainRepository;
import org.slr.TrainParcelAdvisorSL.service.TrainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TrainServiceImpl implements TrainService {

    private final TrainRepository trainRepository;

    @Override
    public List<TrainListResponse> getTrainList() {
        return trainRepository.findByActiveTrue().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TrainListResponse addTrain(TrainRequest request) {
        Train train = new Train();
        train.setTrainNumber(request.getTrainNumber());
        train.setName(request.getName());
        train.setDepartureTime(request.getDepartureTime());
        train.setArrivalTime(request.getArrivalTime());
        train.setDepartureStation(request.getDepartureStation());
        train.setDestinationStation(request.getDestinationStation());
        train.setActive(request.getActive() != null ? request.getActive() : true);
        Train saved = trainRepository.save(train);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public TrainListResponse updateTrain(Long id, TrainRequest request) {
        Train train = trainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found with id: " + id));
        train.setTrainNumber(request.getTrainNumber());
        train.setName(request.getName());
        train.setDepartureTime(request.getDepartureTime());
        train.setArrivalTime(request.getArrivalTime());
        train.setDepartureStation(request.getDepartureStation());
        train.setDestinationStation(request.getDestinationStation());
        if (request.getActive() != null) {
            train.setActive(request.getActive());
        }
        Train saved = trainRepository.save(train);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public TrainListResponse changeTrainStatus(Long id, boolean active) {
        Train train = trainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found with id: " + id));
        train.setActive(active);
        Train saved = trainRepository.save(train);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteTrain(Long id) {
        if (!trainRepository.existsById(id)) {
            throw new ResourceNotFoundException("Train not found with id: " + id);
        }
        trainRepository.deleteById(id);
    }

    private TrainListResponse convertToResponse(Train train) {
        return TrainListResponse.builder()
                .id(train.getId())
                .trainNumber(train.getTrainNumber())
                .name(train.getName())
                .departureTime(train.getDepartureTime())
                .arrivalTime(train.getArrivalTime())
                .departureStation(train.getDepartureStation())
                .destinationStation(train.getDestinationStation())
                .active(train.isActive())
                .createdDateTime(train.getCreatedDateTime())
                .updatedDateTime(train.getUpdatedDateTime())
                .build();
    }
}
