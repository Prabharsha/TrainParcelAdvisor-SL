package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.models.request.admin.ChangeUserStatusRequest;
import org.slr.TrainParcelAdvisorSL.models.request.admin.StationRequest;
import org.slr.TrainParcelAdvisorSL.models.request.admin.TrainRequest;
import org.slr.TrainParcelAdvisorSL.models.request.admin.UpdateParcelStatusRequest;
import org.slr.TrainParcelAdvisorSL.models.request.admin.UpdateTicketStatusRequest;
import org.slr.TrainParcelAdvisorSL.models.request.signup.SignUpRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.DestinationService;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.slr.TrainParcelAdvisorSL.service.TicketBookingService;
import org.slr.TrainParcelAdvisorSL.service.TrainService;
import org.slr.TrainParcelAdvisorSL.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
@AllArgsConstructor
public class AdminController {

    private final UserService userService;
    private final TrainService trainService;
    private final DestinationService destinationService;
    private final ParcelService parcelService;
    private final TicketBookingService ticketBookingService;

    // -------- Registration --------
    @PostMapping("/register")
    public DefaultResponse registerUser(@RequestBody SignUpRequest request) {
        return userService.signUp(request);
    }

    // -------- Dashboard --------
    @GetMapping("/dashboard")
    public DefaultResponse getDashboard() {
        return DefaultResponse.success(userService.getDashboardStats());
    }

    // -------- User Management --------
    @GetMapping("/users")
    public DefaultResponse getUsers() {
        return DefaultResponse.success(userService.getUserList());
    }

    @PutMapping("/users/status")
    public DefaultResponse changeUserStatus(@RequestBody ChangeUserStatusRequest request) {
        return userService.changeUserStatus(request);
    }

    // -------- Station Management --------
    @GetMapping("/stations")
    public DefaultResponse getStations() {
        return DefaultResponse.success(destinationService.getDestinationList());
    }

    @PostMapping("/stations")
    public DefaultResponse addStation(@RequestBody StationRequest request) {
        return DefaultResponse.success("Station added", destinationService.addStation(request));
    }

    @PutMapping("/stations/{id}")
    public DefaultResponse updateStation(@PathVariable Long id, @RequestBody StationRequest request) {
        return DefaultResponse.success("Station updated", destinationService.updateStation(id, request));
    }

    @PatchMapping("/stations/{id}/status")
    public DefaultResponse changeStationStatus(@PathVariable Long id, @RequestParam boolean active) {
        return DefaultResponse.success("Station status changed", destinationService.changeStationStatus(id, active));
    }

    @DeleteMapping("/stations/{id}")
    public DefaultResponse deleteStation(@PathVariable Long id) {
        destinationService.deleteStation(id);
        return DefaultResponse.success("Station deleted successfully");
    }

    // -------- Train Management --------
    @GetMapping("/trains")
    public DefaultResponse getTrains() {
        return DefaultResponse.success(trainService.getTrainList());
    }

    @PostMapping("/trains")
    public DefaultResponse addTrain(@RequestBody TrainRequest request) {
        return DefaultResponse.success("Train added", trainService.addTrain(request));
    }

    @PutMapping("/trains/{id}")
    public DefaultResponse updateTrain(@PathVariable Long id, @RequestBody TrainRequest request) {
        return DefaultResponse.success("Train updated", trainService.updateTrain(id, request));
    }

    @PatchMapping("/trains/{id}/status")
    public DefaultResponse changeTrainStatus(@PathVariable Long id, @RequestParam boolean active) {
        return DefaultResponse.success("Train status changed", trainService.changeTrainStatus(id, active));
    }

    @DeleteMapping("/trains/{id}")
    public DefaultResponse deleteTrain(@PathVariable Long id) {
        trainService.deleteTrain(id);
        return DefaultResponse.success("Train deleted successfully");
    }

    // -------- Parcel Management --------

    /**
     * GET /api/admin/parcels?search=...&status=PENDING&deliveryDate=2026-03-02
     * Returns summary stats + filtered parcel list for Manage Parcels screen.
     */
    @GetMapping("/parcels")
    public DefaultResponse getParcels(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ParcelStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deliveryDate) {
        return DefaultResponse.success(parcelService.getAllParcels(search, status, deliveryDate));
    }

    /**
     * PATCH /api/admin/parcels/{trackingNumber}/status
     * Update status of a specific parcel.
     */
    @PatchMapping("/parcels/{trackingNumber}/status")
    public DefaultResponse updateParcelStatus(
            @PathVariable String trackingNumber,
            @RequestBody UpdateParcelStatusRequest request) {
        parcelService.updateParcelStatus(trackingNumber, request.getStatus(),
                request.getUpdatedBy(), request.getRemarks());
        return DefaultResponse.success("Parcel status updated successfully");
    }

    // -------- Ticket Management --------

    /**
     * GET /api/admin/tickets?search=...&status=CONFIRMED&seatClass=FIRST&travelDate=2026-03-02
     * Returns summary stats + filtered ticket list for Manage Tickets screen.
     */
    @GetMapping("/tickets")
    public DefaultResponse getTickets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) String seatClass,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate travelDate) {
        return DefaultResponse.success(ticketBookingService.getAllTickets(search, status, seatClass, travelDate));
    }

    /**
     * PATCH /api/admin/tickets/{bookingReference}/status
     * Update status of a specific ticket booking.
     */
    @PatchMapping("/tickets/{bookingReference}/status")
    public DefaultResponse updateTicketStatus(
            @PathVariable String bookingReference,
            @RequestBody UpdateTicketStatusRequest request) {
        ticketBookingService.updateTicketStatus(bookingReference, request.getStatus(),
                request.getUpdatedBy(), request.getRemarks());
        return DefaultResponse.success("Ticket status updated successfully");
    }
}

