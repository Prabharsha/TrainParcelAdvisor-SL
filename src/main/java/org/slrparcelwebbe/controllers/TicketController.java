package org.slrparcelwebbe.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slrparcelwebbe.models.request.ticket.TicketBookingRequest;
import org.slrparcelwebbe.models.request.ticket.TicketCancellationRequest;
import org.slrparcelwebbe.models.request.ticket.TrainSearchRequest;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.models.response.ticket.TicketBookingResponse;
import org.slrparcelwebbe.models.response.ticket.TrainAvailabilityResponse;
import org.slrparcelwebbe.service.TicketBookingService;
import org.slrparcelwebbe.service.TrainSearchService;
import org.slrparcelwebbe.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for passenger ticket booking operations
 * Accessible to all users (customers)
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
public class TicketController {

    private final TrainSearchService trainSearchService;
    private final TicketBookingService ticketBookingService;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    /**
     * Search available trains
     * POST /api/tickets/search
     */
    @PostMapping("/search")
    public ResponseEntity<DefaultResponse> searchTrains(@Valid @RequestBody TrainSearchRequest request) {
        try {
            LOGGER.log(Level.INFO, "Searching trains from {0} to {1}",
                new Object[]{request.getSourceStation(), request.getDestinationStation()});

            List<TrainAvailabilityResponse> trains = trainSearchService.searchTrains(request);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Trains retrieved successfully",
                trains
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error searching trains: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Get train availability by route ID
     * GET /api/tickets/availability/{trainRouteId}
     */
    @GetMapping("/availability/{trainRouteId}")
    public ResponseEntity<DefaultResponse> getTrainAvailability(@PathVariable Long trainRouteId) {
        try {
            TrainAvailabilityResponse availability = trainSearchService.getTrainRouteAvailability(trainRouteId);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Train availability retrieved successfully",
                availability
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting train availability: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Get trains by date
     * GET /api/tickets/trains?date=2024-12-31
     */
    @GetMapping("/trains")
    public ResponseEntity<DefaultResponse> getTrainsByDate(@RequestParam String date) {
        try {
            LocalDate travelDate = LocalDate.parse(date);
            List<TrainAvailabilityResponse> trains = trainSearchService.getTrainsByDate(travelDate);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Trains retrieved successfully",
                trains
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting trains by date: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Create a new ticket booking
     * POST /api/tickets/book
     */
    @PostMapping("/book")
    public ResponseEntity<DefaultResponse> bookTicket(@Valid @RequestBody TicketBookingRequest request) {
        try {
            LOGGER.log(Level.INFO, "Creating ticket booking for route ID: {0}", request.getTrainRouteId());

            // TODO: Get user ID from security context when authenticated
            Long userId = null;

            TicketBookingResponse booking = ticketBookingService.createBooking(request, userId);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Ticket booked successfully",
                booking
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error booking ticket: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Get booking by reference number
     * GET /api/tickets/booking/{reference}
     */
    @GetMapping("/booking/{reference}")
    public ResponseEntity<DefaultResponse> getBooking(@PathVariable String reference) {
        try {
            TicketBookingResponse booking = ticketBookingService.getBookingByReference(reference);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Booking retrieved successfully",
                booking
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting booking: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Get bookings by NIC
     * GET /api/tickets/bookings/nic/{nic}
     */
    @GetMapping("/bookings/nic/{nic}")
    public ResponseEntity<DefaultResponse> getBookingsByNic(@PathVariable String nic) {
        try {
            List<TicketBookingResponse> bookings = ticketBookingService.getBookingsByNic(nic);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Bookings retrieved successfully",
                bookings
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting bookings by NIC: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Get bookings by email
     * GET /api/tickets/bookings/email/{email}
     */
    @GetMapping("/bookings/email/{email}")
    public ResponseEntity<DefaultResponse> getBookingsByEmail(@PathVariable String email) {
        try {
            List<TicketBookingResponse> bookings = ticketBookingService.getBookingsByEmail(email);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Bookings retrieved successfully",
                bookings
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting bookings by email: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Cancel a booking
     * POST /api/tickets/cancel
     */
    @PostMapping("/cancel")
    public ResponseEntity<DefaultResponse> cancelBooking(@Valid @RequestBody TicketCancellationRequest request) {
        try {
            LOGGER.log(Level.INFO, "Cancelling booking: {0}", request.getBookingReference());

            TicketBookingResponse booking = ticketBookingService.cancelBooking(request);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Booking cancelled successfully",
                booking
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error cancelling booking: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }

    /**
     * Get user's bookings (requires authentication)
     * GET /api/tickets/my-bookings
     */
    @GetMapping("/my-bookings")
    public ResponseEntity<DefaultResponse> getMyBookings() {
        try {
            // TODO: Get user ID from security context
            Long userId = 1L; // Placeholder

            List<TicketBookingResponse> bookings = ticketBookingService.getBookingsByUserId(userId);

            return ResponseEntity.ok(DefaultResponse.success(
                ResponseUtil.SUCCESS,
                "Bookings retrieved successfully",
                bookings
            ));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting user bookings: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                DefaultResponse.error(ResponseUtil.FAILED, e.getMessage())
            );
        }
    }
}
