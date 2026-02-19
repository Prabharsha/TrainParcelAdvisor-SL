package org.slrparcelwebbe.controllers;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slrparcelwebbe.models.request.SignUp.SignUpRequest;
import org.slrparcelwebbe.models.request.admin.ChangeUserStatusRequest;
import org.slrparcelwebbe.models.request.admin.TrainRequest;
import org.slrparcelwebbe.models.request.admin.StationRequest;
import org.slrparcelwebbe.models.request.admin.TrainRouteRequest;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.models.response.admin.DashboardStatsResponse;
import org.slrparcelwebbe.models.response.admin.UserListResponse;
import org.slrparcelwebbe.models.response.user.TrainListResponse;
import org.slrparcelwebbe.models.response.admin.StationResponse;
import org.slrparcelwebbe.models.response.ticket.TrainRouteResponse;
import org.slrparcelwebbe.models.response.ticket.TicketBookingResponse;
import org.slrparcelwebbe.service.UserService;
import org.slrparcelwebbe.service.TrainService;
import org.slrparcelwebbe.service.DestinationService;
import org.slrparcelwebbe.service.TrainRouteService;
import org.slrparcelwebbe.service.TicketBookingService;
import org.slrparcelwebbe.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.slrparcelwebbe.controllers.UserController.getDefaultResponseResponseEntity;

@RestController
@AllArgsConstructor
@RequestMapping("/api/admin")
// @PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserService userService;
    private final TrainService trainService;
    private final DestinationService destinationService;
    private final TrainRouteService trainRouteService;
    private final TicketBookingService ticketBookingService;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @PostMapping("/users/register")
    public ResponseEntity<DefaultResponse> registerUser(@RequestBody SignUpRequest signUpRequest) {
        DefaultResponse response = userService.signUp(signUpRequest);
        return responseHandler(response);
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<DefaultResponse> getDashboardStats() {
        try {
            DashboardStatsResponse stats = userService.getDashboardStats();
            return ResponseEntity.ok(DefaultResponse.success(ResponseUtil.SUCCESS, "Dashboard statistics retrieved successfully", stats));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving dashboard stats: " + e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, "Failed to retrieve dashboard statistics"));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<DefaultResponse> getUserList() {
        try {
            List<UserListResponse> users = userService.getUserList();
            return ResponseEntity.ok(DefaultResponse.success(ResponseUtil.SUCCESS, "User list retrieved successfully", users));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving user list: " + e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, "Failed to retrieve user list"));
        }
    }

    @PostMapping("/users/status")
    public ResponseEntity<DefaultResponse> changeUserStatus(@RequestBody ChangeUserStatusRequest request) {
        try {
            DefaultResponse response = userService.changeUserStatus(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing user status: " + e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(DefaultResponse.internalServerError(ResponseUtil.INTERNAL_SERVER_ERROR, "Failed to change user status"));
        }
    }

    @PostMapping("/trains")
    public ResponseEntity<DefaultResponse> addTrain(@Valid @RequestBody TrainRequest request) {
        try {
            TrainListResponse train = trainService.addTrain(request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train added successfully",
                    train));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding train: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @PostMapping("/trains/{id}")
    public ResponseEntity<DefaultResponse> updateTrain(
            @PathVariable Long id,
            @Valid @RequestBody TrainRequest request) {
        try {
            TrainListResponse train = trainService.updateTrain(id, request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train updated successfully",
                    train));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating train: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/trains/{id}/status")
    public ResponseEntity<DefaultResponse> changeTrainStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        try {
            TrainListResponse train = trainService.changeTrainStatus(id, active);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train status updated successfully",
                    train));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing train status: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/trains/{id}")
    public ResponseEntity<DefaultResponse> deleteTrain(@PathVariable Long id) {
        try {
            trainService.deleteTrain(id);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train deleted successfully",
                    null));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting train: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @PostMapping("/stations")
    public ResponseEntity<DefaultResponse> addStation(@Valid @RequestBody StationRequest request) {
        try {
            StationResponse station = destinationService.addStation(request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Station added successfully",
                    station));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding station: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @PostMapping("/stations/{id}")
    public ResponseEntity<DefaultResponse> updateStation(
            @PathVariable Long id,
            @Valid @RequestBody StationRequest request) {
        try {
            StationResponse station = destinationService.updateStation(id, request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Station updated successfully",
                    station));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating station: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/stations/{id}/status")
    public ResponseEntity<DefaultResponse> changeStationStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        try {
            StationResponse station = destinationService.changeStationStatus(id, active);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Station status updated successfully",
                    station));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing station status: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/stations/delete/{id}")
    public ResponseEntity<DefaultResponse> deleteStation(@PathVariable Long id) {
        try {
            destinationService.deleteStation(id);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Station deleted successfully",
                    null));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting station: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    // ==================== Train Route Management ====================

    @PostMapping("/train-routes")
    public ResponseEntity<DefaultResponse> createTrainRoute(@Valid @RequestBody TrainRouteRequest request) {
        try {
            TrainRouteResponse route = trainRouteService.createTrainRoute(request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train route created successfully",
                    route));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating train route: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/train-routes")
    public ResponseEntity<DefaultResponse> getAllTrainRoutes() {
        try {
            List<TrainRouteResponse> routes = trainRouteService.getAllTrainRoutes();
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train routes retrieved successfully",
                    routes));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting train routes: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/train-routes/{id}")
    public ResponseEntity<DefaultResponse> getTrainRoute(@PathVariable Long id) {
        try {
            TrainRouteResponse route = trainRouteService.getTrainRouteById(id);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train route retrieved successfully",
                    route));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting train route: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @PostMapping("/train-routes/{id}")
    public ResponseEntity<DefaultResponse> updateTrainRoute(
            @PathVariable Long id,
            @Valid @RequestBody TrainRouteRequest request) {
        try {
            TrainRouteResponse route = trainRouteService.updateTrainRoute(id, request);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train route updated successfully",
                    route));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating train route: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/train-routes/{id}/status")
    public ResponseEntity<DefaultResponse> changeTrainRouteStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        try {
            TrainRouteResponse route = trainRouteService.changeRouteStatus(id, active);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train route status updated successfully",
                    route));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing train route status: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/train-routes/delete/{id}")
    public ResponseEntity<DefaultResponse> deleteTrainRoute(@PathVariable Long id) {
        try {
            trainRouteService.deleteTrainRoute(id);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train route deleted successfully",
                    null));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting train route: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    @GetMapping("/train-routes/train/{trainId}")
    public ResponseEntity<DefaultResponse> getRoutesByTrain(@PathVariable Long trainId) {
        try {
            List<TrainRouteResponse> routes = trainRouteService.getRoutesByTrainId(trainId);
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "Train routes retrieved successfully",
                    routes));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting routes by train: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    // ==================== Ticket Booking Management ====================

    @GetMapping("/bookings")
    public ResponseEntity<DefaultResponse> getAllBookings() {
        try {
            List<TicketBookingResponse> bookings = ticketBookingService.getAllBookings();
            return ResponseEntity.ok(DefaultResponse.success(
                    ResponseUtil.SUCCESS,
                    "All bookings retrieved successfully",
                    bookings));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting all bookings: " + e.getMessage(), e);
            return ResponseEntity.badRequest().body(
                    DefaultResponse.error(ResponseUtil.FAILED, e.getMessage()));
        }
    }

    private ResponseEntity<DefaultResponse> responseHandler(DefaultResponse response) {
        return getDefaultResponseResponseEntity(response);
    }
}
