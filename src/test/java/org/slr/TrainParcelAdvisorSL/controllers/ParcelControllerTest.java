package org.slr.TrainParcelAdvisorSL.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelTrackingResponse;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ParcelController.class)
@DisplayName("ParcelController Integration Tests")
class ParcelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParcelService parcelService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // ──────────────────────── POST /api/parcel/calculate ─────────────

    @Nested
    @DisplayName("POST /api/parcel/calculate")
    class CalculateCharges {

        @Test
        @WithMockUser
        @DisplayName("Should return 200 with calculated charges")
        void shouldReturnCalculatedCharges() throws Exception {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .weightInKg(5.0)
                    .build();

            ParcelCalculationResponse calcResponse = ParcelCalculationResponse.builder()
                    .baseRate(100.0)
                    .weightCharge(375.0)
                    .typeCharge(100.0)
                    .total(575.0)
                    .currency("LKR")
                    .build();

            when(parcelService.calculateCharges(any(ParcelCalculationRequest.class)))
                    .thenReturn(calcResponse);

            mockMvc.perform(post("/api/parcel/calculate")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Charges calculated"))
                    .andExpect(jsonPath("$.data.total").value(575.0))
                    .andExpect(jsonPath("$.data.currency").value("LKR"));
        }
    }

    // ──────────────────────── POST /api/parcel/book ──────────────────

    @Nested
    @DisplayName("POST /api/parcel/book")
    class BookParcel {

        @Test
        @WithMockUser
        @DisplayName("Should return 200 with tracking number on successful booking")
        void shouldReturnTrackingNumber() throws Exception {
            ParcelBookingRequest request = ParcelBookingRequest.builder()
                    .senderName("John Doe")
                    .senderAddress("123 Main St")
                    .senderNic("123456789V")
                    .senderMobile("0771234567")
                    .senderEmail("john@example.com")
                    .startingDestination("KDY")
                    .destination("CMB")
                    .receiverName("Jane Smith")
                    .receiverAddress("456 Lake Rd")
                    .receiverEmail("jane@example.com")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .date(LocalDate.now().plusDays(2))
                    .weightInKg(5.0)
                    .trainNumber("T001")
                    .build();

            when(parcelService.bookParcel(any(ParcelBookingRequest.class)))
                    .thenReturn("TPAABCD1234");

            mockMvc.perform(post("/api/parcel/book")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.message").value("Parcel booked successfully"))
                    .andExpect(jsonPath("$.data").value("TPAABCD1234"));
        }
    }

    // ──────────────── GET /api/parcel/track/{trackingNumber} ─────────

    @Nested
    @DisplayName("GET /api/parcel/track/{trackingNumber}")
    class TrackParcel {

        @Test
        @WithMockUser
        @DisplayName("Should return tracking info for valid tracking number")
        void shouldReturnTrackingInfo() throws Exception {
            ParcelTrackingResponse trackingResponse = ParcelTrackingResponse.builder()
                    .trackingNumber("TPAABCD1234")
                    .senderName("John Doe")
                    .status(ParcelStatus.PENDING)
                    .build();

            when(parcelService.trackParcel("TPAABCD1234")).thenReturn(trackingResponse);

            mockMvc.perform(get("/api/parcel/track/TPAABCD1234")
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data.trackingNumber").value("TPAABCD1234"))
                    .andExpect(jsonPath("$.data.status").value("PENDING"));
        }
    }
}

