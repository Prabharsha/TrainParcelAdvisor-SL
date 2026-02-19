package org.slrparcelwebbe.service.impl;

import lombok.RequiredArgsConstructor;
import org.slrparcelwebbe.entities.Train;
import org.slrparcelwebbe.entities.TrainRoute;
import org.slrparcelwebbe.exceptions.ApiBadRequestException;
import org.slrparcelwebbe.exceptions.ResourceNotFoundException;
import org.slrparcelwebbe.models.request.admin.TrainRouteRequest;
import org.slrparcelwebbe.models.response.ticket.TrainRouteResponse;
import org.slrparcelwebbe.repository.TrainRepository;
import org.slrparcelwebbe.repository.TrainRouteRepository;
import org.slrparcelwebbe.service.TrainRouteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainRouteServiceImpl implements TrainRouteService {

    private final TrainRouteRepository trainRouteRepository;
    private final TrainRepository trainRepository;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @Override
    @Transactional
    public TrainRouteResponse createTrainRoute(TrainRouteRequest request) {
        try {
            LOGGER.log(Level.INFO, "Creating train route for train ID: {0}", request.getTrainId());

            Train train = trainRepository.findById(request.getTrainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train not found"));

            // Check if route already exists
            Optional<TrainRoute> existingRoute = trainRouteRepository.findByTrainAndDateAndStations(
                request.getTrainId(),
                request.getTravelDate(),
                request.getSourceStation(),
                request.getDestinationStation()
            );

            if (existingRoute.isPresent()) {
                throw new ApiBadRequestException("Train route already exists for this train, date, and stations");
            }

            TrainRoute trainRoute = TrainRoute.builder()
                .train(train)
                .sourceStation(request.getSourceStation())
                .destinationStation(request.getDestinationStation())
                .travelDate(request.getTravelDate())
                .firstClassTotalSeats(request.getFirstClassTotalSeats())
                .firstClassAvailableSeats(request.getFirstClassTotalSeats())
                .secondClassTotalSeats(request.getSecondClassTotalSeats())
                .secondClassAvailableSeats(request.getSecondClassTotalSeats())
                .thirdClassTotalSeats(request.getThirdClassTotalSeats())
                .thirdClassAvailableSeats(request.getThirdClassTotalSeats())
                .firstClassPrice(request.getFirstClassPrice())
                .secondClassPrice(request.getSecondClassPrice())
                .thirdClassPrice(request.getThirdClassPrice())
                .active(request.getActive())
                .build();

            TrainRoute savedRoute = trainRouteRepository.save(trainRoute);
            LOGGER.log(Level.INFO, "Train route created successfully with ID: {0}", savedRoute.getId());

            return convertToResponse(savedRoute);

        } catch (ResourceNotFoundException | ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating train route: " + e.getMessage(), e);
            throw new RuntimeException("Failed to create train route", e);
        }
    }

    @Override
    @Transactional
    public TrainRouteResponse updateTrainRoute(Long id, TrainRouteRequest request) {
        try {
            LOGGER.log(Level.INFO, "Updating train route ID: {0}", id);

            TrainRoute trainRoute = trainRouteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train route not found"));

            Train train = trainRepository.findById(request.getTrainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train not found"));

            // Calculate already booked seats
            int firstClassBooked = trainRoute.getFirstClassTotalSeats() - trainRoute.getFirstClassAvailableSeats();
            int secondClassBooked = trainRoute.getSecondClassTotalSeats() - trainRoute.getSecondClassAvailableSeats();
            int thirdClassBooked = trainRoute.getThirdClassTotalSeats() - trainRoute.getThirdClassAvailableSeats();

            // Validate new total seats are not less than booked seats
            if (request.getFirstClassTotalSeats() < firstClassBooked) {
                throw new ApiBadRequestException("Cannot reduce first class seats below already booked: " + firstClassBooked);
            }
            if (request.getSecondClassTotalSeats() < secondClassBooked) {
                throw new ApiBadRequestException("Cannot reduce second class seats below already booked: " + secondClassBooked);
            }
            if (request.getThirdClassTotalSeats() < thirdClassBooked) {
                throw new ApiBadRequestException("Cannot reduce third class seats below already booked: " + thirdClassBooked);
            }

            trainRoute.setTrain(train);
            trainRoute.setSourceStation(request.getSourceStation());
            trainRoute.setDestinationStation(request.getDestinationStation());
            trainRoute.setTravelDate(request.getTravelDate());
            trainRoute.setFirstClassTotalSeats(request.getFirstClassTotalSeats());
            trainRoute.setFirstClassAvailableSeats(request.getFirstClassTotalSeats() - firstClassBooked);
            trainRoute.setSecondClassTotalSeats(request.getSecondClassTotalSeats());
            trainRoute.setSecondClassAvailableSeats(request.getSecondClassTotalSeats() - secondClassBooked);
            trainRoute.setThirdClassTotalSeats(request.getThirdClassTotalSeats());
            trainRoute.setThirdClassAvailableSeats(request.getThirdClassTotalSeats() - thirdClassBooked);
            trainRoute.setFirstClassPrice(request.getFirstClassPrice());
            trainRoute.setSecondClassPrice(request.getSecondClassPrice());
            trainRoute.setThirdClassPrice(request.getThirdClassPrice());
            trainRoute.setActive(request.getActive());

            TrainRoute updatedRoute = trainRouteRepository.save(trainRoute);
            LOGGER.log(Level.INFO, "Train route updated successfully: {0}", id);

            return convertToResponse(updatedRoute);

        } catch (ResourceNotFoundException | ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating train route: " + e.getMessage(), e);
            throw new RuntimeException("Failed to update train route", e);
        }
    }

    @Override
    @Transactional
    public void deleteTrainRoute(Long id) {
        try {
            LOGGER.log(Level.INFO, "Deleting train route ID: {0}", id);

            TrainRoute trainRoute = trainRouteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train route not found"));

            // Check if any bookings exist (seats are booked)
            int totalBooked = (trainRoute.getFirstClassTotalSeats() - trainRoute.getFirstClassAvailableSeats())
                + (trainRoute.getSecondClassTotalSeats() - trainRoute.getSecondClassAvailableSeats())
                + (trainRoute.getThirdClassTotalSeats() - trainRoute.getThirdClassAvailableSeats());

            if (totalBooked > 0) {
                throw new ApiBadRequestException("Cannot delete train route with existing bookings");
            }

            trainRouteRepository.delete(trainRoute);
            LOGGER.log(Level.INFO, "Train route deleted successfully: {0}", id);

        } catch (ResourceNotFoundException | ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting train route: " + e.getMessage(), e);
            throw new RuntimeException("Failed to delete train route", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainRouteResponse> getAllTrainRoutes() {
        try {
            List<TrainRoute> routes = trainRouteRepository.findAll();
            return routes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting all train routes: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get train routes", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainRouteResponse> getRoutesByTrainId(Long trainId) {
        try {
            List<TrainRoute> routes = trainRouteRepository.findByTrainId(trainId);
            return routes.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting routes by train ID: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get train routes", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TrainRouteResponse getTrainRouteById(Long id) {
        try {
            TrainRoute trainRoute = trainRouteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train route not found"));

            return convertToResponse(trainRoute);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting train route: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get train route", e);
        }
    }

    @Override
    @Transactional
    public TrainRouteResponse changeRouteStatus(Long id, boolean active) {
        try {
            LOGGER.log(Level.INFO, "Changing train route status: {0} to {1}", new Object[]{id, active});

            TrainRoute trainRoute = trainRouteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train route not found"));

            trainRoute.setActive(active);
            TrainRoute updatedRoute = trainRouteRepository.save(trainRoute);

            return convertToResponse(updatedRoute);

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing route status: " + e.getMessage(), e);
            throw new RuntimeException("Failed to change route status", e);
        }
    }

    private TrainRouteResponse convertToResponse(TrainRoute route) {
        return TrainRouteResponse.builder()
            .id(route.getId())
            .trainId(route.getTrain().getId())
            .trainNumber(route.getTrain().getTrainNumber())
            .trainName(route.getTrain().getName())
            .sourceStation(route.getSourceStation())
            .destinationStation(route.getDestinationStation())
            .travelDate(route.getTravelDate())
            .firstClassTotalSeats(route.getFirstClassTotalSeats())
            .firstClassAvailableSeats(route.getFirstClassAvailableSeats())
            .secondClassTotalSeats(route.getSecondClassTotalSeats())
            .secondClassAvailableSeats(route.getSecondClassAvailableSeats())
            .thirdClassTotalSeats(route.getThirdClassTotalSeats())
            .thirdClassAvailableSeats(route.getThirdClassAvailableSeats())
            .firstClassPrice(route.getFirstClassPrice())
            .secondClassPrice(route.getSecondClassPrice())
            .thirdClassPrice(route.getThirdClassPrice())
            .active(route.isActive())
            .createdDateTime(route.getCreatedDateTime())
            .updatedDateTime(route.getUpdatedDateTime())
            .build();
    }
}
