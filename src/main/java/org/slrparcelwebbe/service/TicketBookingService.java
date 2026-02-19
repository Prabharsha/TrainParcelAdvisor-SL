package org.slrparcelwebbe.service;

import org.slrparcelwebbe.models.request.ticket.TicketBookingRequest;
import org.slrparcelwebbe.models.request.ticket.TicketCancellationRequest;
import org.slrparcelwebbe.models.response.ticket.TicketBookingResponse;

import java.util.List;

public interface TicketBookingService {

    /**
     * Create a new ticket booking
     * @param request Booking details
     * @param userId Optional user ID if user is logged in
     * @return Created booking details
     */
    TicketBookingResponse createBooking(TicketBookingRequest request, Long userId);

    /**
     * Get booking by reference number
     * @param bookingReference The booking reference
     * @return Booking details
     */
    TicketBookingResponse getBookingByReference(String bookingReference);

    /**
     * Get all bookings for a user
     * @param userId The user ID
     * @return List of bookings
     */
    List<TicketBookingResponse> getBookingsByUserId(Long userId);

    /**
     * Get bookings by NIC/Passport
     * @param nic The NIC or passport number
     * @return List of bookings
     */
    List<TicketBookingResponse> getBookingsByNic(String nic);

    /**
     * Get bookings by email
     * @param email The contact email
     * @return List of bookings
     */
    List<TicketBookingResponse> getBookingsByEmail(String email);

    /**
     * Cancel a booking
     * @param request Cancellation details
     * @return Updated booking details
     */
    TicketBookingResponse cancelBooking(TicketCancellationRequest request);

    /**
     * Get all bookings (Admin only)
     * @return List of all bookings
     */
    List<TicketBookingResponse> getAllBookings();
}
