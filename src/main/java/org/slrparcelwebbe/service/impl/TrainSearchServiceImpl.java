package org.slrparcelwebbe.service.impl;

import lombok.RequiredArgsConstructor;
import org.slrparcelwebbe.entities.TrainRoute;
import org.slrparcelwebbe.exceptions.ResourceNotFoundException;
import org.slrparcelwebbe.models.request.ticket.TrainSearchRequest;
import org.slrparcelwebbe.models.response.ticket.ClassAvailability;
import org.slrparcelwebbe.models.response.ticket.TrainAvailabilityResponse;
import org.slrparcelwebbe.repository.TrainRouteRepository;
import org.slrparcelwebbe.service.TrainSearchService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainSearchServiceImpl implements TrainSearchService {

    private final TrainRouteRepository trainRouteRepository;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @Override
    @Transactional(readOnly = true)
    public List<TrainAvailabilityResponse> searchTrains(TrainSearchRequest request) {
        try {
            LOGGER.log(Level.INFO, "Searching trains from {0} to {1} on {2}",
                new Object[]{request.getSourceStation(), request.getDestinationStation(), request.getTravelDate()});

            List<TrainRoute> routes = trainRouteRepository.findAvailableRoutes(
                request.getSourceStation(),
                request.getDestinationStation(),
                request.getTravelDate()
            );

            return routes.stream()
                .map(this::convertToAvailabilityResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error searching trains: " + e.getMessage(), e);
            throw new RuntimeException("Failed to search trains", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TrainAvailabilityResponse getTrainRouteAvailability(Long trainRouteId) {
        try {
            TrainRoute route = trainRouteRepository.findById(trainRouteId)
                .orElseThrow(() -> new ResourceNotFoundException("Train route not found"));

            return convertToAvailabilityResponse(route);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting train route availability: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get train route availability", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainAvailabilityResponse> getTrainsByDate(LocalDate travelDate) {
        try {
            List<TrainRoute> routes = trainRouteRepository.findByTravelDateAndActiveTrue(travelDate);

            return routes.stream()
                .map(this::convertToAvailabilityResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting trains by date: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get trains by date", e);
        }
    }

    private TrainAvailabilityResponse convertToAvailabilityResponse(TrainRoute route) {
        List<ClassAvailability> availabilities = new ArrayList<>();

        // First Class
        availabilities.add(ClassAvailability.builder()
            .className("FIRST_CLASS")
            .availableSeats(route.getFirstClassAvailableSeats())
            .totalSeats(route.getFirstClassTotalSeats())
            .price(route.getFirstClassPrice())
            .available(route.getFirstClassAvailableSeats() > 0)
            .build());

        // Second Class
        availabilities.add(ClassAvailability.builder()
            .className("SECOND_CLASS")
            .availableSeats(route.getSecondClassAvailableSeats())
            .totalSeats(route.getSecondClassTotalSeats())
            .price(route.getSecondClassPrice())
            .available(route.getSecondClassAvailableSeats() > 0)
            .build());

        // Third Class
        availabilities.add(ClassAvailability.builder()
            .className("THIRD_CLASS")
            .availableSeats(route.getThirdClassAvailableSeats())
            .totalSeats(route.getThirdClassTotalSeats())
            .price(route.getThirdClassPrice())
            .available(route.getThirdClassAvailableSeats() > 0)
            .build());

        boolean hasAvailability = route.getFirstClassAvailableSeats() > 0
            || route.getSecondClassAvailableSeats() > 0
            || route.getThirdClassAvailableSeats() > 0;

        return TrainAvailabilityResponse.builder()
            .trainRouteId(route.getId())
            .trainId(route.getTrain().getId())
            .trainNumber(route.getTrain().getTrainNumber())
            .trainName(route.getTrain().getName())
            .sourceStation(route.getSourceStation())
            .destinationStation(route.getDestinationStation())
            .travelDate(route.getTravelDate())
            .departureTime(route.getTrain().getDepartureTime())
            .arrivalTime(route.getTrain().getArrivalTime())
            .classAvailabilities(availabilities)
            .hasAvailability(hasAvailability)
            .build();
    }
}
