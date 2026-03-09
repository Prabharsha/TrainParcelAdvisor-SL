package org.slr.TrainParcelAdvisorSL.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelTrackingResponse;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.slr.TrainParcelAdvisorSL.utils.ParcelErrorMessages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@DisplayName("CustomerController Integration Tests")
class CustomerControllerTest {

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

    // ──────── POST /api/customer/parcel/calculate ────────────────────

    @Nested
    @DisplayName("POST /api/customer/parcel/calculate")
    class CalculateCharges {

        @Test
        @DisplayName("Should return calculated charges successfully")
        void shouldReturnCalculatedCharges() throws Exception {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB").parcelType("STANDARD")
                    .numberOfParcels(1).weightInKg(5.0).build();

            ParcelCalculationResponse calcResponse = ParcelCalculationResponse.builder()
                    .baseRate(100.0).weightCharge(375.0).typeCharge(100.0)
                    .total(575.0).currency("LKR").build();

            when(parcelService.calculateCharges(any())).thenReturn(calcResponse);

            mockMvc.perform(post("/api/customer/parcel/calculate")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data.total").value(575.0));
        }
    }

    // ──────── POST /api/customer/parcel/book ─────────────────────────

    @Nested
    @DisplayName("POST /api/customer/parcel/book")
    class BookParcel {

        @Test
        @DisplayName("Should book parcel and return tracking number")
        void shouldBookParcelSuccessfully() throws Exception {
            ParcelBookingRequest request = ParcelBookingRequest.builder()
                    .senderName("John Doe").senderAddress("123 Main St")
                    .senderNic("123456789V").senderMobile("0771234567")
                    .senderEmail("john@example.com").startingDestination("KDY")
                    .destination("CMB").receiverName("Jane Smith")
                    .receiverAddress("456 Lake Rd").receiverEmail("jane@example.com")
                    .parcelType("STANDARD").numberOfParcels(1)
                    .date(LocalDate.now().plusDays(2)).weightInKg(5.0)
                    .trainNumber("T001").build();

            when(parcelService.bookParcel(any())).thenReturn("TPA12345678");

            mockMvc.perform(post("/api/customer/parcel/book")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data").value("TPA12345678"));
        }
    }

    // ──────── GET /api/customer/parcel/track/{trackingNumber} ────────

    @Nested
    @DisplayName("GET /api/customer/parcel/track/{trackingNumber}")
    class TrackParcel {

        @Test
        @DisplayName("Should return parcel tracking response")
        void shouldReturnTrackingInfo() throws Exception {
            ParcelTrackingResponse trackingResponse = ParcelTrackingResponse.builder()
                    .trackingNumber("TPA12345678")
                    .status(ParcelStatus.IN_TRANSIT)
                    .senderName("John Doe")
                    .build();

            when(parcelService.trackParcel("TPA12345678")).thenReturn(trackingResponse);

            mockMvc.perform(get("/api/customer/parcel/track/TPA12345678"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.trackingNumber").value("TPA12345678"))
                    .andExpect(jsonPath("$.data.status").value("IN_TRANSIT"));
        }

        @Test
        @DisplayName("Should propagate exception when tracking number not found")
        void shouldHandleNotFound() throws Exception {
            when(parcelService.trackParcel("INVALID")).thenThrow(
                    new ApiBadRequestException(ParcelErrorMessages.TRACKING_NUMBER_NOT_FOUND));

            // Exception will be thrown - depends on global exception handler
            mockMvc.perform(get("/api/customer/parcel/track/INVALID"))
                    .andExpect(status().is4xxClientError());
        }
    }

    // ──────── GET /api/customer/parcel/my-parcels/{nic} ──────────────

    @Nested
    @DisplayName("GET /api/customer/parcel/my-parcels/{nic}")
    class MyParcels {

        @Test
        @DisplayName("Should return parcel list for given NIC")
        void shouldReturnParcelsForNic() throws Exception {
            ParcelTrackingResponse parcel = ParcelTrackingResponse.builder()
                    .trackingNumber("TPA12345678")
                    .status(ParcelStatus.PENDING)
                    .build();

            when(parcelService.getParcelsBySenderNic("123456789V")).thenReturn(List.of(parcel));

            mockMvc.perform(get("/api/customer/parcel/my-parcels/123456789V"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(200))
                    .andExpect(jsonPath("$.data[0].trackingNumber").value("TPA12345678"));
        }

        @Test
        @DisplayName("Should return empty list when no parcels found for NIC")
        void shouldReturnEmptyListForUnknownNic() throws Exception {
            when(parcelService.getParcelsBySenderNic("999999999V")).thenReturn(List.of());

            mockMvc.perform(get("/api/customer/parcel/my-parcels/999999999V"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data").isEmpty());
        }
    }
}

