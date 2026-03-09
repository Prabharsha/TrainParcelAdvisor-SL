package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.entities.Destination;
import org.slr.TrainParcelAdvisorSL.entities.TicketBooking;
import org.slr.TrainParcelAdvisorSL.entities.Train;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;
import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;
import org.slr.TrainParcelAdvisorSL.models.request.ticket.TicketBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.ticket.TicketCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.TicketManagementResponse;
import org.slr.TrainParcelAdvisorSL.models.response.ticket.TicketBookingResponse;
import org.slr.TrainParcelAdvisorSL.models.response.ticket.TicketCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.ticket.TicketTrackingResponse;
import org.slr.TrainParcelAdvisorSL.repository.DestinationRepository;
import org.slr.TrainParcelAdvisorSL.repository.PriceConfigRepository;
import org.slr.TrainParcelAdvisorSL.repository.TicketBookingRepository;
import org.slr.TrainParcelAdvisorSL.repository.TrainRepository;
import org.slr.TrainParcelAdvisorSL.service.EmailService;
import org.slr.TrainParcelAdvisorSL.service.QRCodeService;
import org.slr.TrainParcelAdvisorSL.service.TicketBookingService;
import org.slr.TrainParcelAdvisorSL.utils.TicketErrorMessages;
import org.slr.TrainParcelAdvisorSL.utils.TicketValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TicketBookingServiceImpl implements TicketBookingService {

    private final TicketBookingRepository ticketBookingRepository;
    private final DestinationRepository destinationRepository;
    private final TrainRepository trainRepository;
    private final PriceConfigRepository priceConfigRepository;
    private final QRCodeService qrCodeService;
    private final EmailService emailService;

    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    // Seat class multipliers
    private static final double FIRST_CLASS_MULTIPLIER = 3.0;
    private static final double SECOND_CLASS_MULTIPLIER = 2.0;
    private static final double THIRD_CLASS_MULTIPLIER = 1.0;
    private static final double BASE_TICKET_RATE = 50.0; // LKR per unit distance

    @Override
    public TicketCalculationResponse calculateFare(TicketCalculationRequest request) {
        try {
            TicketValidator.validateNumberOfPassengers(request.getNumberOfPassengers());
            TicketValidator.validateStations(request.getOriginStation(), request.getDestinationStation());

            Destination origin = destinationRepository.findByCode(request.getOriginStation());
            if (origin == null) {
                throw new ApiBadRequestException(TicketErrorMessages.ORIGIN_STATION_NOT_FOUND);
            }

            Destination destination = destinationRepository.findByCode(request.getDestinationStation());
            if (destination == null) {
                throw new ApiBadRequestException(TicketErrorMessages.DESTINATION_STATION_NOT_FOUND);
            }

            double seatMultiplier = getSeatClassMultiplier(request.getSeatClass());
            double distanceFactor = Math.abs(destination.getDistanceMultiplier() - origin.getDistanceMultiplier());
            if (distanceFactor == 0) distanceFactor = 1.0;

            double baseFare = BASE_TICKET_RATE * request.getNumberOfPassengers();
            double distanceCharge = baseFare * distanceFactor;
            double classCharge = distanceCharge * (seatMultiplier - 1.0);
            double totalFare = baseFare + distanceCharge + classCharge;

            // Estimate duration based on distance
            long estimatedMinutes = (long) (distanceFactor * 30); // 30 min per unit distance
            String estimatedDuration = String.format("%dh %dm", estimatedMinutes / 60, estimatedMinutes % 60);

            return TicketCalculationResponse.builder()
                    .baseFare(baseFare)
                    .distanceCharge(distanceCharge)
                    .classMultiplierCharge(classCharge)
                    .totalFare(totalFare)
                    .currency("LKR")
                    .estimatedDuration(estimatedDuration)
                    .build();
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error calculating fare: " + e.getMessage(), e);
            throw new RuntimeException(TicketErrorMessages.CALCULATION_FAILED, e);
        }
    }

    @Override
    @Transactional
    public TicketBookingResponse bookTicket(TicketBookingRequest request) {
        try {
            TicketValidator.validatePassengerName(request.getPassengerName());
            TicketValidator.validateNic(request.getPassengerNic());
            TicketValidator.validateMobile(request.getPassengerMobile());
            TicketValidator.validateTravelDate(request.getTravelDate());
            TicketValidator.validateNumberOfPassengers(request.getNumberOfPassengers());
            TicketValidator.validateStations(request.getOriginStation(), request.getDestinationStation());

            Destination origin = destinationRepository.findByCode(request.getOriginStation());
            if (origin == null) {
                throw new ApiBadRequestException(TicketErrorMessages.ORIGIN_STATION_NOT_FOUND);
            }

            Destination destination = destinationRepository.findByCode(request.getDestinationStation());
            if (destination == null) {
                throw new ApiBadRequestException(TicketErrorMessages.DESTINATION_STATION_NOT_FOUND);
            }

            Train train = trainRepository.findByTrainNumber(request.getTrainNumber());
            if (train == null) {
                throw new ApiBadRequestException(TicketErrorMessages.TRAIN_NOT_FOUND);
            }

            // Calculate fare
            TicketCalculationRequest calcRequest = TicketCalculationRequest.builder()
                    .originStation(request.getOriginStation())
                    .destinationStation(request.getDestinationStation())
                    .numberOfPassengers(request.getNumberOfPassengers())
                    .seatClass(request.getSeatClass())
                    .build();
            TicketCalculationResponse fareResponse = calculateFare(calcRequest);

            // Generate booking reference
            String bookingReference = "TPA" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            // Estimate arrival time
            String estimatedArrival = estimateArrivalTime(train, origin, destination);

            // Generate QR code
            String qrContent = qrCodeService.generateTicketQRCodeContent(
                    bookingReference, request.getTravelDate().toString(), request.getPassengerNic());
            BufferedImage qrCodeImage = qrCodeService.generateQRCode(qrContent, 200, 200);

            // Create booking
            TicketBooking booking = TicketBooking.builder()
                    .bookingReference(bookingReference)
                    .passengerName(request.getPassengerName())
                    .passengerNic(request.getPassengerNic())
                    .passengerMobile(request.getPassengerMobile())
                    .passengerEmail(request.getPassengerEmail())
                    .originStation(request.getOriginStation())
                    .destinationStation(request.getDestinationStation())
                    .trainNumber(request.getTrainNumber())
                    .travelDate(request.getTravelDate())
                    .numberOfPassengers(request.getNumberOfPassengers())
                    .totalFare(fareResponse.getTotalFare())
                    .status(BookingStatus.CONFIRMED)
                    .seatClass(request.getSeatClass() != null ? request.getSeatClass() : "THIRD")
                    .qrCodeContent(qrContent)
                    .estimatedArrivalTime(estimatedArrival)
                    .build();

            ticketBookingRepository.save(booking);

            // Send confirmation email
            try {
                emailService.sendTicketBookingConfirmation(
                        bookingReference, request.getPassengerEmail(),
                        request.getPassengerName(), request.getTrainNumber(),
                        request.getOriginStation(), request.getDestinationStation(),
                        request.getTravelDate().toString(), fareResponse.getTotalFare(),
                        qrCodeImage);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to send ticket booking email: " + e.getMessage());
            }

            return convertToBookingResponse(booking);
        } catch (ApiBadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error booking ticket: " + e.getMessage(), e);
            throw new RuntimeException(TicketErrorMessages.BOOKING_FAILED, e);
        }
    }

    @Override
    public TicketTrackingResponse trackBooking(String bookingReference) {
        TicketBooking booking = ticketBookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ApiBadRequestException(TicketErrorMessages.BOOKING_REFERENCE_NOT_FOUND));
        return convertToTrackingResponse(booking);
    }

    @Override
    public List<TicketBookingResponse> getBookingsByPassengerNic(String passengerNic) {
        return ticketBookingRepository.findByPassengerNicOrderByCreatedDateTimeDesc(passengerNic)
                .stream()
                .map(this::convertToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TicketManagementResponse getAllTickets(String search, BookingStatus status, String seatClass, LocalDate travelDate) {
        String searchTerm = (search != null && !search.isBlank()) ? search.trim() : null;
        String seatClassFilter = (seatClass != null && !seatClass.isBlank()) ? seatClass.trim() : null;

        List<TicketBooking> tickets = ticketBookingRepository.findAllWithFilters(status, seatClassFilter, travelDate, searchTerm);

        long totalTickets = ticketBookingRepository.count();
        long activeBookings = ticketBookingRepository.countByStatus(BookingStatus.CONFIRMED)
                + ticketBookingRepository.countByStatus(BookingStatus.PENDING);
        long completed = ticketBookingRepository.countByStatus(BookingStatus.COMPLETED);
        BigDecimal totalRevenueBd = ticketBookingRepository.sumAllTotalFares();
        double totalRevenue = totalRevenueBd != null ? totalRevenueBd.doubleValue() : 0.0;

        TicketManagementResponse.Stats stats = TicketManagementResponse.Stats.builder()
                .totalTickets(totalTickets)
                .activeBookings(activeBookings)
                .completed(completed)
                .totalRevenue(totalRevenue)
                .build();

        List<TicketManagementResponse.TicketListItem> items = tickets.stream()
                .map(t -> TicketManagementResponse.TicketListItem.builder()
                        .id(t.getId())
                        .bookingReference(t.getBookingReference())
                        .passengerName(t.getPassengerName())
                        .passengerNic(t.getPassengerNic())
                        .passengerMobile(t.getPassengerMobile())
                        .passengerEmail(t.getPassengerEmail())
                        .originStation(t.getOriginStation())
                        .destinationStation(t.getDestinationStation())
                        .trainNumber(t.getTrainNumber())
                        .travelDate(t.getTravelDate())
                        .numberOfPassengers(t.getNumberOfPassengers())
                        .totalFare(t.getTotalFare())
                        .seatClass(t.getSeatClass())
                        .status(t.getStatus())
                        .statusUpdatedAt(t.getStatusUpdatedAt())
                        .remarks(t.getRemarks())
                        .createdDateTime(t.getCreatedDateTime())
                        .build())
                .collect(Collectors.toList());

        return TicketManagementResponse.builder()
                .stats(stats)
                .tickets(items)
                .totalCount(items.size())
                .build();
    }

    @Override
    @Transactional
    public void updateTicketStatus(String bookingReference, BookingStatus newStatus, String updatedBy, String remarks) {
        TicketBooking booking = ticketBookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ApiBadRequestException(TicketErrorMessages.BOOKING_REFERENCE_NOT_FOUND));
        booking.setStatus(newStatus);
        booking.setStatusUpdatedAt(LocalDateTime.now());
        booking.setStatusUpdatedBy(updatedBy);
        if (remarks != null && !remarks.isBlank()) {
            booking.setRemarks(remarks);
        }
        ticketBookingRepository.save(booking);
    }

    private double getSeatClassMultiplier(String seatClass) {
        if (seatClass == null) return THIRD_CLASS_MULTIPLIER;
        return switch (seatClass.toUpperCase()) {
            case "FIRST" -> FIRST_CLASS_MULTIPLIER;
            case "SECOND" -> SECOND_CLASS_MULTIPLIER;
            default -> THIRD_CLASS_MULTIPLIER;
        };
    }

    private String estimateArrivalTime(Train train, Destination origin, Destination destination) {
        if (train.getDepartureTime() != null && train.getArrivalTime() != null) {
            Duration totalDuration = Duration.between(train.getDepartureTime(), train.getArrivalTime());
            if (totalDuration.isNegative()) {
                totalDuration = totalDuration.plusDays(1);
            }
            double distanceFactor = Math.abs(destination.getDistanceMultiplier() - origin.getDistanceMultiplier());
            long estimatedMinutes = (long) (distanceFactor * 30);
            LocalTime estimated = train.getDepartureTime().plusMinutes(estimatedMinutes);
            return estimated.toString();
        }
        return "N/A";
    }

    private TicketBookingResponse convertToBookingResponse(TicketBooking booking) {
        return TicketBookingResponse.builder()
                .bookingReference(booking.getBookingReference())
                .passengerName(booking.getPassengerName())
                .passengerNic(booking.getPassengerNic())
                .passengerMobile(booking.getPassengerMobile())
                .passengerEmail(booking.getPassengerEmail())
                .originStation(booking.getOriginStation())
                .destinationStation(booking.getDestinationStation())
                .trainNumber(booking.getTrainNumber())
                .travelDate(booking.getTravelDate())
                .numberOfPassengers(booking.getNumberOfPassengers())
                .totalFare(booking.getTotalFare())
                .status(booking.getStatus())
                .seatClass(booking.getSeatClass())
                .qrCodeContent(booking.getQrCodeContent())
                .estimatedArrivalTime(booking.getEstimatedArrivalTime())
                .createdDateTime(booking.getCreatedDateTime())
                .build();
    }

    private TicketTrackingResponse convertToTrackingResponse(TicketBooking booking) {
        return TicketTrackingResponse.builder()
                .bookingReference(booking.getBookingReference())
                .passengerName(booking.getPassengerName())
                .originStation(booking.getOriginStation())
                .destinationStation(booking.getDestinationStation())
                .trainNumber(booking.getTrainNumber())
                .travelDate(booking.getTravelDate())
                .numberOfPassengers(booking.getNumberOfPassengers())
                .totalFare(booking.getTotalFare())
                .status(booking.getStatus())
                .seatClass(booking.getSeatClass())
                .estimatedArrivalTime(booking.getEstimatedArrivalTime())
                .remarks(booking.getRemarks())
                .statusUpdatedAt(booking.getStatusUpdatedAt())
                .createdDateTime(booking.getCreatedDateTime())
                .build();
    }
}
