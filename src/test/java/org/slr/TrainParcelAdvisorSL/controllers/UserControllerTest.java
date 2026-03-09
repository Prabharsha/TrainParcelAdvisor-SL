package org.slr.TrainParcelAdvisorSL.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slr.TrainParcelAdvisorSL.models.request.login.UserLoginCredentialsRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.DestinationListResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.ParcelTypeResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.TrainListResponse;
import org.slr.TrainParcelAdvisorSL.service.DestinationService;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.slr.TrainParcelAdvisorSL.service.TrainService;
import org.slr.TrainParcelAdvisorSL.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("UserController Integration Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;
    @MockBean
    private TrainService trainService;
    @MockBean
    private DestinationService destinationService;
    @MockBean
    private ParcelService parcelService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // ──────────────────── POST /api/user/login ───────────────────────

    @Nested
    @DisplayName("POST /api/user/login")
    class Login {

        @Test
        @DisplayName("Should return 200 on successful login (no auth required)")
        void shouldReturnSuccessOnLogin() throws Exception {
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("admin", "password");
            DefaultResponse successResponse = DefaultResponse.success("Logged in successfully", null);

            when(userService.login(any(UserLoginCredentialsRequest.class))).thenReturn(successResponse);

            mockMvc.perform(post("/api/user/login")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Logged in successfully"));
        }

        @Test
        @DisplayName("Should return 200 with error body for invalid credentials")
        void shouldReturnErrorForInvalidCredentials() throws Exception {
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("admin", "wrongpass");
            DefaultResponse errorResponse = DefaultResponse.error("Invalid Username or Password. Recheck and try again");

            when(userService.login(any(UserLoginCredentialsRequest.class))).thenReturn(errorResponse);

            mockMvc.perform(post("/api/user/login")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(400));
        }
    }

    // ──────────────────── GET /api/user/trains ───────────────────────

    @Nested
    @DisplayName("GET /api/user/trains")
    class GetTrains {

        @Test
        @DisplayName("Should return train list (no auth required)")
        void shouldReturnTrainList() throws Exception {
            TrainListResponse train = TrainListResponse.builder()
                    .trainNumber("T001").name("Express").build();
            when(trainService.getTrainList()).thenReturn(List.of(train));

            mockMvc.perform(get("/api/user/trains"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data[0].trainNumber").value("T001"));
        }
    }

    // ─────────────────── GET /api/user/destinations ──────────────────

    @Nested
    @DisplayName("GET /api/user/destinations")
    class GetDestinations {

        @Test
        @DisplayName("Should return destination list (no auth required)")
        void shouldReturnDestinationList() throws Exception {
            DestinationListResponse dest = DestinationListResponse.builder()
                    .code("CMB").name("Colombo").build();
            when(destinationService.getDestinationList()).thenReturn(List.of(dest));

            mockMvc.perform(get("/api/user/destinations"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data[0].code").value("CMB"));
        }
    }

    // ─────────────────── GET /api/user/parcel-types ──────────────────

    @Nested
    @DisplayName("GET /api/user/parcel-types")
    class GetParcelTypes {

        @Test
        @DisplayName("Should return parcel types list (no auth required)")
        void shouldReturnParcelTypeList() throws Exception {
            ParcelTypeResponse pt = ParcelTypeResponse.builder()
                    .code("STANDARD").name("Standard").multiplier(1.0).active(true).build();
            when(parcelService.getParcelTypeDetails()).thenReturn(List.of(pt));

            mockMvc.perform(get("/api/user/parcel-types"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data[0].code").value("STANDARD"));
        }
    }
}

