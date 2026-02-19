package org.slrparcelwebbe.service.impl;

import lombok.RequiredArgsConstructor;
import org.slrparcelwebbe.entities.Passenger;
import org.slrparcelwebbe.entities.TicketBooking;
import org.slrparcelwebbe.entities.TrainRoute;
import org.slrparcelwebbe.entities.User;
import org.slrparcelwebbe.enums.TicketClass;
import org.slrparcelwebbe.enums.TicketStatus;
import org.slrparcelwebbe.exceptions.ApiBadRequestException;
import org.slrparcelwebbe.exceptions.ResourceNotFoundException;
import org.slrparcelwebbe.models.request.ticket.PassengerRequest;
import org.slrparcelwebbe.models.request.ticket.TicketBookingRequest;
import org.slrparcelwebbe.models.request.ticket.TicketCancellationRequest;
import org.slrparcelwebbe.models.response.ticket.PassengerResponse;
import org.slrparcelwebbe.models.response.ticket.TicketBookingResponse;
import org.slrparcelwebbe.repository.TicketBookingRepository;
import org.slrparcelwebbe.repository.TrainRouteRepository;
import org.slrparcelwebbe.repository.UserRepository;
import org.slrparcelwebbe.service.EmailService;
import org.slrparcelwebbe.service.TicketBookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketBookingServiceImpl implements TicketBookingService {

    private final TicketBookingRepository ticketBookingRepository;
    private final TrainRouteRepository trainRouteRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @Override
    @Transactional
    public TicketBookingResponse createBooking(TicketBookingRequest request, Long userId) {
        try {
            LOGGER.log(Level.INFO, "Creating booking for train route ID: {0}", request.getTrainRouteId());

            // Validate train route exists
            TrainRoute trainRoute = trainRouteRepository.findById(request.getTrainRouteId())
                .orElseThrow(() -> new ResourceNotFoundException("Train route not found"));

            if (!trainRoute.isActive()) {
                throw new ApiBadRequestException("Train route is not active");
            }

            // Validate ticket class
            TicketClass ticketClass = TicketClass.valueOf(request.getTicketClass());

            // Validate number of passengers matches number of seats
            if (request.getPassengers().size() != request.getNumberOfSeats()) {
                throw new ApiBadRequestException("Number of passengers must match number of seats");
            }

            // Check seat availability and reserve seats
            synchronized (this) {
                if (!trainRoute.reserveSeats(ticketClass, request.getNumberOfSeats())) {
                    throw new ApiBadRequestException("Insufficient seats available for " + ticketClass.getDisplayName());
                }
                trainRouteRepository.save(trainRoute);
            }

            // Calculate total price
            Double pricePerSeat = trainRoute.getPrice(ticketClass);
            Double totalPrice = pricePerSeat * request.getNumberOfSeats();

            // Get user if userId is provided
            User user = null;
            if (userId != null) {
                user = userRepository.findById(userId).orElse(null);
            }

            // Generate booking reference
            String bookingReference = generateBookingReference();

            // Create ticket booking
            TicketBooking booking = TicketBooking.builder()
                .bookingReference(bookingReference)
                .trainRoute(trainRoute)
                .user(user)
                .ticketClass(ticketClass)
                .numberOfSeats(request.getNumberOfSeats())
                .totalPrice(totalPrice)
                .status(TicketStatus.BOOKED)
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .bookedByName(request.getBookedByName())
                .bookedByNic(request.getBookedByNic())
                .remarks(request.getRemarks())
                .build();

            // Add passengers
            for (PassengerRequest passengerReq : request.getPassengers()) {
                Passenger passenger = Passenger.builder()
                    .fullName(passengerReq.getFullName())
                    .nicOrPassport(passengerReq.getNicOrPassport())
                    .age(passengerReq.getAge())
                    .gender(passengerReq.getGender())
                    .build();
                booking.addPassenger(passenger);
            }

            // Save booking
            TicketBooking savedBooking = ticketBookingRepository.save(booking);

            // Send confirmation email
            try {
                sendBookingConfirmationEmail(savedBooking);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to send confirmation email: " + e.getMessage(), e);
            }

            LOGGER.log(Level.INFO, "Booking created successfully with reference: {0}", bookingReference);
            return convertToResponse(savedBooking);

        } catch (ResourceNotFoundException | ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating booking: " + e.getMessage(), e);
            throw new RuntimeException("Failed to create booking", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TicketBookingResponse getBookingByReference(String bookingReference) {
        try {
            TicketBooking booking = ticketBookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

            return convertToResponse(booking);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting booking: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get booking", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketBookingResponse> getBookingsByUserId(Long userId) {
        try {
            List<TicketBooking> bookings = ticketBookingRepository.findByUserId(userId);
            return bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting bookings by user: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get bookings", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketBookingResponse> getBookingsByNic(String nic) {
        try {
            List<TicketBooking> bookings = ticketBookingRepository.findByBookedByNic(nic);
            return bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting bookings by NIC: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get bookings", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketBookingResponse> getBookingsByEmail(String email) {
        try {
            List<TicketBooking> bookings = ticketBookingRepository.findByContactEmail(email);
            return bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting bookings by email: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get bookings", e);
        }
    }

    @Override
    @Transactional
    public TicketBookingResponse cancelBooking(TicketCancellationRequest request) {
        try {
            LOGGER.log(Level.INFO, "Cancelling booking: {0}", request.getBookingReference());

            TicketBooking booking = ticketBookingRepository.findByBookingReference(request.getBookingReference())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

            if (booking.getStatus() == TicketStatus.CANCELLED) {
                throw new ApiBadRequestException("Booking is already cancelled");
            }

            if (booking.getStatus() == TicketStatus.COMPLETED) {
                throw new ApiBadRequestException("Cannot cancel completed booking");
            }

            // Release seats back to train route
            TrainRoute trainRoute = booking.getTrainRoute();
            trainRoute.releaseSeats(booking.getTicketClass(), booking.getNumberOfSeats());
            trainRouteRepository.save(trainRoute);

            // Update booking status
            booking.setStatus(TicketStatus.CANCELLED);
            booking.setCancelledAt(LocalDateTime.now());
            booking.setCancelledBy(request.getCancelledBy());
            booking.setCancellationReason(request.getCancellationReason());

            TicketBooking updatedBooking = ticketBookingRepository.save(booking);

            // Send cancellation email
            try {
                sendCancellationEmail(updatedBooking);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to send cancellation email: " + e.getMessage(), e);
            }

            LOGGER.log(Level.INFO, "Booking cancelled successfully: {0}", request.getBookingReference());
            return convertToResponse(updatedBooking);

        } catch (ResourceNotFoundException | ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error cancelling booking: " + e.getMessage(), e);
            throw new RuntimeException("Failed to cancel booking", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketBookingResponse> getAllBookings() {
        try {
            List<TicketBooking> bookings = ticketBookingRepository.findAll();
            return bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting all bookings: " + e.getMessage(), e);
            throw new RuntimeException("Failed to get bookings", e);
        }
    }

    private String generateBookingReference() {
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return "TKT" + timestamp + uuid;
    }

    private TicketBookingResponse convertToResponse(TicketBooking booking) {
        TrainRoute route = booking.getTrainRoute();

        List<PassengerResponse> passengers = booking.getPassengers().stream()
            .map(p -> PassengerResponse.builder()
                .id(p.getId())
                .fullName(p.getFullName())
                .nicOrPassport(p.getNicOrPassport())
                .age(p.getAge())
                .gender(p.getGender())
                .build())
            .collect(Collectors.toList());

        return TicketBookingResponse.builder()
            .id(booking.getId())
            .bookingReference(booking.getBookingReference())
            .trainNumber(route.getTrain().getTrainNumber())
            .trainName(route.getTrain().getName())
            .sourceStation(route.getSourceStation())
            .destinationStation(route.getDestinationStation())
            .travelDate(route.getTravelDate())
            .departureTime(route.getTrain().getDepartureTime())
            .arrivalTime(route.getTrain().getArrivalTime())
            .ticketClass(booking.getTicketClass().name())
            .numberOfSeats(booking.getNumberOfSeats())
            .totalPrice(booking.getTotalPrice())
            .status(booking.getStatus().name())
            .passengers(passengers)
            .contactEmail(booking.getContactEmail())
            .contactPhone(booking.getContactPhone())
            .bookedByName(booking.getBookedByName())
            .bookedByNic(booking.getBookedByNic())
            .bookedAt(booking.getCreatedDateTime())
            .cancelledAt(booking.getCancelledAt())
            .cancellationReason(booking.getCancellationReason())
            .remarks(booking.getRemarks())
            .build();
    }

    private void sendBookingConfirmationEmail(TicketBooking booking) {
        String subject = "Booking Confirmation - " + booking.getBookingReference();
        String body = buildConfirmationEmailBody(booking);
        emailService.sendEmail(booking.getContactEmail(), subject, body);
    }

    private void sendCancellationEmail(TicketBooking booking) {
        String subject = "Booking Cancellation - " + booking.getBookingReference();
        String body = buildCancellationEmailBody(booking);
        emailService.sendEmail(booking.getContactEmail(), subject, body);
    }

    private String buildConfirmationEmailBody(TicketBooking booking) {
        TrainRoute route = booking.getTrainRoute();
        return String.format("""
            Dear %s,
            
            Your ticket booking has been confirmed!
            
            Booking Reference: %s
            Train: %s (%s)
            From: %s
            To: %s
            Date: %s
            Departure Time: %s
            Class: %s
            Seats: %d
            Total Price: LKR %.2f
            
            Please arrive at the station at least 30 minutes before departure.
            
            Thank you for choosing Sri Lanka Railways!
            """,
            booking.getBookedByName(),
            booking.getBookingReference(),
            route.getTrain().getName(),
            route.getTrain().getTrainNumber(),
            route.getSourceStation(),
            route.getDestinationStation(),
            route.getTravelDate(),
            route.getTrain().getDepartureTime(),
            booking.getTicketClass().getDisplayName(),
            booking.getNumberOfSeats(),
            booking.getTotalPrice()
        );
    }

    private String buildCancellationEmailBody(TicketBooking booking) {
        return String.format("""
            Dear %s,
            
            Your ticket booking has been cancelled.
            
            Booking Reference: %s
            Cancellation Date: %s
            
            If you have any questions, please contact our customer support.
            
            Thank you for choosing Sri Lanka Railways!
            """,
            booking.getBookedByName(),
            booking.getBookingReference(),
            booking.getCancelledAt()
        );
    }
}
