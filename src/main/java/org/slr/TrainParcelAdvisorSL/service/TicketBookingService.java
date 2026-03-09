package org.slr.TrainParcelAdvisorSL.service;

import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;
import org.slr.TrainParcelAdvisorSL.models.request.ticket.TicketBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.ticket.TicketCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.TicketManagementResponse;
import org.slr.TrainParcelAdvisorSL.models.response.ticket.TicketBookingResponse;
import org.slr.TrainParcelAdvisorSL.models.response.ticket.TicketCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.ticket.TicketTrackingResponse;

import java.time.LocalDate;
import java.util.List;

public interface TicketBookingService {
    TicketCalculationResponse calculateFare(TicketCalculationRequest request);
    TicketBookingResponse bookTicket(TicketBookingRequest request);
    TicketTrackingResponse trackBooking(String bookingReference);
    List<TicketBookingResponse> getBookingsByPassengerNic(String passengerNic);
    TicketManagementResponse getAllTickets(String search, BookingStatus status, String seatClass, LocalDate travelDate);
    void updateTicketStatus(String bookingReference, BookingStatus newStatus, String updatedBy, String remarks);
}
