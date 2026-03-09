package org.slr.TrainParcelAdvisorSL.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slr.TrainParcelAdvisorSL.models.request.admin.StationRequest;
import org.slr.TrainParcelAdvisorSL.models.request.admin.TrainRequest;
import org.slr.TrainParcelAdvisorSL.models.request.signup.SignUpRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.StationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.UserListResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.TrainListResponse;
import org.slr.TrainParcelAdvisorSL.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
@DisplayName("AdminController Integration Tests")
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private UserService userService;
    @MockBean private TrainService trainService;
    @MockBean private DestinationService destinationService;
    @MockBean private ParcelService parcelService;
    @MockBean private TicketBookingService ticketBookingService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // ──────── POST /api/admin/register ───────────────────────────────

    @Nested
    @DisplayName("POST /api/admin/register")
    class Register {

        @Test
        @DisplayName("Should register user successfully (no auth required)")
        void shouldRegisterSuccessfully() throws Exception {
            SignUpRequest request = new SignUpRequest("newuser", "password", "new@test.com",
                    "New User", "987654321V", "0771111111", "STATION_MASTER", "CMB");
            DefaultResponse success = DefaultResponse.success("User registered successfully.");

            when(userService.signUp(any(SignUpRequest.class))).thenReturn(success);

            mockMvc.perform(post("/api/admin/register")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("User registered successfully."));
        }
    }

    // ──────── GET /api/admin/users ────────────────────────────────────

    @Nested
    @DisplayName("GET /api/admin/users")
    class GetUsers {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should return user list for authenticated admin")
        void shouldReturnUserList() throws Exception {
            UserListResponse user = UserListResponse.builder()
                    .id(1L).username("admin").email("admin@test.com")
                    .role("ADMIN").status("ACTIVE").build();
            when(userService.getUserList()).thenReturn(List.of(user));

            mockMvc.perform(get("/api/admin/users").with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data[0].username").value("admin"));
        }
    }

    // ──────── POST /api/admin/stations ────────────────────────────────

    @Nested
    @DisplayName("POST /api/admin/stations")
    class AddStation {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should add station and return response")
        void shouldAddStation() throws Exception {
            StationRequest request = new StationRequest("NUW", "Nuwara Eliya", 3.0, "Hill station", true);
            StationResponse stationResponse = StationResponse.builder()
                    .id(2L).code("NUW").name("Nuwara Eliya").distanceMultiplier(3.0).active(true).build();

            when(destinationService.addStation(any(StationRequest.class))).thenReturn(stationResponse);

            mockMvc.perform(post("/api/admin/stations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Station added"))
                    .andExpect(jsonPath("$.data.code").value("NUW"));
        }
    }

    // ──────── PUT /api/admin/stations/{id} ───────────────────────────

    @Nested
    @DisplayName("PUT /api/admin/stations/{id}")
    class UpdateStation {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should update station details")
        void shouldUpdateStation() throws Exception {
            StationRequest request = new StationRequest("NUW", "Nuwara Eliya Updated", 3.5, "Updated", true);
            StationResponse stationResponse = StationResponse.builder()
                    .id(2L).code("NUW").name("Nuwara Eliya Updated").active(true).build();

            when(destinationService.updateStation(eq(2L), any(StationRequest.class))).thenReturn(stationResponse);

            mockMvc.perform(put("/api/admin/stations/2")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Station updated"));
        }
    }

    // ──────── DELETE /api/admin/stations/{id} ────────────────────────

    @Nested
    @DisplayName("DELETE /api/admin/stations/{id}")
    class DeleteStation {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should delete station by id")
        void shouldDeleteStation() throws Exception {
            doNothing().when(destinationService).deleteStation(1L);

            mockMvc.perform(delete("/api/admin/stations/1").with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Station deleted successfully"));
        }
    }

    // ──────── POST /api/admin/trains ─────────────────────────────────

    @Nested
    @DisplayName("POST /api/admin/trains")
    class AddTrain {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should add train and return response")
        void shouldAddTrain() throws Exception {
            TrainRequest request = new TrainRequest("T999", "Night Mail",
                    LocalTime.of(22, 0), LocalTime.of(6, 0), "CMB", "KDY", true);
            TrainListResponse trainResponse = TrainListResponse.builder()
                    .id(5L).trainNumber("T999").name("Night Mail").active(true).build();

            when(trainService.addTrain(any(TrainRequest.class))).thenReturn(trainResponse);

            mockMvc.perform(post("/api/admin/trains")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Train added"))
                    .andExpect(jsonPath("$.data.trainNumber").value("T999"));
        }
    }

    // ──────── DELETE /api/admin/trains/{id} ──────────────────────────

    @Nested
    @DisplayName("DELETE /api/admin/trains/{id}")
    class DeleteTrain {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should delete train by id")
        void shouldDeleteTrain() throws Exception {
            doNothing().when(trainService).deleteTrain(1L);

            mockMvc.perform(delete("/api/admin/trains/1").with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Train deleted successfully"));
        }
    }

    // ──────── GET /api/admin/dashboard ───────────────────────────────

    @Nested
    @DisplayName("GET /api/admin/dashboard")
    class Dashboard {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should return dashboard stats")
        void shouldReturnDashboard() throws Exception {
            when(userService.getDashboardStats()).thenReturn(null);

            mockMvc.perform(get("/api/admin/dashboard").with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200));
        }
    }
}

