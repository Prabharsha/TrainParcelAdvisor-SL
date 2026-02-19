package org.slrparcelwebbe.service.impl;

import org.slrparcelwebbe.entities.Train;
import org.slrparcelwebbe.models.request.admin.TrainRequest;
import org.slrparcelwebbe.models.response.user.TrainListResponse;
import org.slrparcelwebbe.repository.TrainRepository;
import org.slrparcelwebbe.service.TrainService;
import org.slrparcelwebbe.utils.ParcelErrorMessages;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class TrainServiceImpl implements TrainService {
    private final TrainRepository trainRepository;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    public TrainServiceImpl(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainListResponse> getTrainList() {
        try {
            List<Train> trains = trainRepository.findAll();
            return trains.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving train list: " + e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve train list", e);
        }
    }

    @Override
    @Transactional
    public TrainListResponse addTrain(TrainRequest request) {
        try {
            // Check if train number already exists
            if (trainRepository.findByTrainNumber(request.getTrainNumber()) != null) {
                throw new RuntimeException("Train number already exists");
            }

            Train train = Train.builder()
                    .trainNumber(request.getTrainNumber())
                    .name(request.getName())
                    .departureTime(request.getDepartureTime())
                    .arrivalTime(request.getArrivalTime())
                    .departureStation(request.getDepartureStation())
                    .destinationStation(request.getDestinationStation())
                    .active(request.getActive())
                    .build();

            Train savedTrain = trainRepository.save(train);
            return convertToResponse(savedTrain);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding train: " + e.getMessage(), e);
            throw new RuntimeException("Failed to add train", e);
        }
    }

    @Override
    @Transactional
    public TrainListResponse updateTrain(Long id, TrainRequest request) {
        try {
            Train train = trainRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Train not found"));

            // Check if new train number already exists (if changed)
            if (!train.getTrainNumber().equals(request.getTrainNumber())) {
                if (trainRepository.findByTrainNumber(request.getTrainNumber()) != null) {
                    throw new RuntimeException("Train number already exists");
                }
            }

            train.setTrainNumber(request.getTrainNumber());
            train.setName(request.getName());
            train.setDepartureTime(request.getDepartureTime());
            train.setArrivalTime(request.getArrivalTime());
            train.setDepartureStation(request.getDepartureStation());
            train.setDestinationStation(request.getDestinationStation());
            train.setActive(request.getActive());

            Train updatedTrain = trainRepository.save(train);
            return convertToResponse(updatedTrain);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating train: " + e.getMessage(), e);
            throw new RuntimeException("Failed to update train", e);
        }
    }

    @Override
    @Transactional
    public TrainListResponse changeTrainStatus(Long id, boolean active) {
        try {
            Train train = trainRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Train not found"));

            train.setActive(active);
            Train updatedTrain = trainRepository.save(train);
            return convertToResponse(updatedTrain);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing train status: " + e.getMessage(), e);
            throw new RuntimeException("Failed to change train status", e);
        }
    }

    @Override
    @Transactional
    public void deleteTrain(Long id) {
        try {
            Train train = trainRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Train not found"));
            trainRepository.delete(train);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting train: " + e.getMessage(), e);
            throw new RuntimeException("Failed to delete train", e);
        }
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