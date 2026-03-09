package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.models.request.ticket.TicketBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.ticket.TicketCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.TicketBookingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ticket")
@AllArgsConstructor
public class TicketBookingController {

    private final TicketBookingService ticketBookingService;

    @PostMapping("/calculate")
    public DefaultResponse calculateFare(@RequestBody TicketCalculationRequest request) {
        return DefaultResponse.success("Fare calculated", ticketBookingService.calculateFare(request));
    }

    @PostMapping("/book")
    public DefaultResponse bookTicket(@RequestBody TicketBookingRequest request) {
        return DefaultResponse.success("Ticket booked successfully", ticketBookingService.bookTicket(request));
    }

    @GetMapping("/track/{bookingReference}")
    public DefaultResponse trackBooking(@PathVariable String bookingReference) {
        return DefaultResponse.success(ticketBookingService.trackBooking(bookingReference));
    }

    @GetMapping("/my-bookings/{nic}")
    public DefaultResponse myBookings(@PathVariable String nic) {
        return DefaultResponse.success(ticketBookingService.getBookingsByPassengerNic(nic));
    }
}
