package org.slr.TrainParcelAdvisorSL.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slr.TrainParcelAdvisorSL.entities.*;
import org.slr.TrainParcelAdvisorSL.enums.ParcelStatus;
import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelCalculationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelCalculationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.parcel.ParcelTrackingResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.ParcelTypeResponse;
import org.slr.TrainParcelAdvisorSL.repository.*;
import org.slr.TrainParcelAdvisorSL.service.impl.ParcelServiceImpl;
import org.slr.TrainParcelAdvisorSL.utils.ParcelErrorMessages;

import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ParcelService Unit Tests")
class ParcelServiceTest {

    @Mock
    private ParcelRepository parcelRepository;
    @Mock
    private DestinationRepository destinationRepository;
    @Mock
    private ParcelTypeRepository parcelTypeRepository;
    @Mock
    private PriceConfigRepository priceConfigRepository;
    @Mock
    private TrainRepository trainRepository;
    @Mock
    private QRCodeService qrCodeService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private ParcelServiceImpl parcelService;

    private Destination destination;
    private ParcelType parcelType;
    private PriceConfig priceConfig;
    private Train train;

    @BeforeEach
    void setUp() {
        destination = Destination.builder()
                .id(1L)
                .code("CMB")
                .name("Colombo")
                .distanceMultiplier(1.5)
                .active(true)
                .build();

        parcelType = ParcelType.builder()
                .id(1L)
                .code("STANDARD")
                .name("Standard")
                .multiplier(1.0)
                .active(true)
                .build();

        priceConfig = PriceConfig.builder()
                .id(1L)
                .code("DEFAULT")
                .name("Default Config")
                .baseRate(100.0)
                .perKgRate(50.0)
                .active(true)
                .build();

        train = Train.builder()
                .id(1L)
                .trainNumber("T001")
                .name("Express Train")
                .active(true)
                .build();
    }

    // ──────────────────── calculateCharges ──────────────────────────

    @Nested
    @DisplayName("calculateCharges")
    class CalculateCharges {

        @Test
        @DisplayName("Should calculate charges correctly for valid input")
        void shouldCalculateChargesCorrectly() {
            // Given
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .weightInKg(5.0)
                    .build();

            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(parcelTypeRepository.findByCode("STANDARD")).thenReturn(parcelType);
            when(priceConfigRepository.findByActiveTrue()).thenReturn(List.of(priceConfig));

            // When
            ParcelCalculationResponse response = parcelService.calculateCharges(request);

            // Then
            // baseRate = 100.0 * 1 = 100.0
            // weightCharge = 50.0 * 5.0 * 1.5 = 375.0
            // typeCharge = 100.0 * 1.0 = 100.0
            // total = 100.0 + 375.0 + 100.0 = 575.0
            assertThat(response).isNotNull();
            assertThat(response.getBaseRate()).isEqualTo(100.0);
            assertThat(response.getWeightCharge()).isEqualTo(375.0);
            assertThat(response.getTypeCharge()).isEqualTo(100.0);
            assertThat(response.getTotal()).isEqualTo(575.0);
            assertThat(response.getCurrency()).isEqualTo("LKR");
        }

        @Test
        @DisplayName("Should calculate charges for multiple parcels")
        void shouldCalculateChargesForMultipleParcels() {
            // Given
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("STANDARD")
                    .numberOfParcels(3)
                    .weightInKg(2.0)
                    .build();

            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(parcelTypeRepository.findByCode("STANDARD")).thenReturn(parcelType);
            when(priceConfigRepository.findByActiveTrue()).thenReturn(List.of(priceConfig));

            // When
            ParcelCalculationResponse response = parcelService.calculateCharges(request);

            // Then
            // baseRate = 100.0 * 3 = 300.0
            assertThat(response.getBaseRate()).isEqualTo(300.0);
        }

        @Test
        @DisplayName("Should throw exception when destination not found")
        void shouldThrowWhenDestinationNotFound() {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("INVALID")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .weightInKg(5.0)
                    .build();

            when(destinationRepository.findByCode("INVALID")).thenReturn(null);

            assertThatThrownBy(() -> parcelService.calculateCharges(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.DESTINATION_NOT_FOUND);
        }

        @Test
        @DisplayName("Should throw exception when parcel type not found")
        void shouldThrowWhenParcelTypeNotFound() {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("INVALID")
                    .numberOfParcels(1)
                    .weightInKg(5.0)
                    .build();

            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(parcelTypeRepository.findByCode("INVALID")).thenReturn(null);

            assertThatThrownBy(() -> parcelService.calculateCharges(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.PARCEL_TYPE_NOT_FOUND);
        }

        @Test
        @DisplayName("Should throw exception when no active price config found")
        void shouldThrowWhenNoPriceConfig() {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .weightInKg(5.0)
                    .build();

            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(parcelTypeRepository.findByCode("STANDARD")).thenReturn(parcelType);
            when(priceConfigRepository.findByActiveTrue()).thenReturn(Collections.emptyList());

            assertThatThrownBy(() -> parcelService.calculateCharges(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.NO_ACTIVE_PRICE_CONFIG);
        }

        @Test
        @DisplayName("Should throw exception for invalid weight (zero)")
        void shouldThrowForZeroWeight() {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .weightInKg(0.0)
                    .build();

            assertThatThrownBy(() -> parcelService.calculateCharges(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_WEIGHT);
        }

        @Test
        @DisplayName("Should throw exception for invalid parcel count (zero)")
        void shouldThrowForZeroParcelCount() {
            ParcelCalculationRequest request = ParcelCalculationRequest.builder()
                    .destination("CMB")
                    .parcelType("STANDARD")
                    .numberOfParcels(0)
                    .weightInKg(5.0)
                    .build();

            assertThatThrownBy(() -> parcelService.calculateCharges(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_PARCEL_COUNT);
        }
    }

    // ──────────────────────── bookParcel ────────────────────────────

    @Nested
    @DisplayName("bookParcel")
    class BookParcel {

        private ParcelBookingRequest validRequest;

        @BeforeEach
        void setUp() {
            validRequest = ParcelBookingRequest.builder()
                    .senderName("John Doe")
                    .senderAddress("123 Main St, Colombo")
                    .senderNic("123456789V")
                    .senderMobile("0771234567")
                    .senderEmail("john@example.com")
                    .startingDestination("KDY")
                    .destination("CMB")
                    .receiverName("Jane Smith")
                    .receiverAddress("456 Lake Rd, Colombo")
                    .receiverEmail("jane@example.com")
                    .parcelType("STANDARD")
                    .numberOfParcels(1)
                    .date(LocalDate.now().plusDays(2))
                    .weightInKg(5.0)
                    .trainNumber("T001")
                    .build();
        }

        @Test
        @DisplayName("Should book parcel and return tracking number")
        void shouldBookParcelSuccessfully() throws Exception {
            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(trainRepository.findByTrainNumber("T001")).thenReturn(train);
            when(parcelTypeRepository.findByCode("STANDARD")).thenReturn(parcelType);
            when(priceConfigRepository.findByActiveTrue()).thenReturn(List.of(priceConfig));
            when(parcelRepository.save(any(Parcel.class))).thenAnswer(inv -> inv.getArgument(0));
            when(qrCodeService.generateParcelQRCodeContent(anyString())).thenReturn("QR_CONTENT");
            when(qrCodeService.generateQRCode(anyString(), anyInt(), anyInt()))
                    .thenReturn(new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB));
            doNothing().when(emailService).sendBookingConfirmation(
                    anyString(), anyString(), anyString(), anyString(), anyString(),
                    anyString(), anyString(), anyString(), anyDouble(), any(BufferedImage.class));

            String trackingNumber = parcelService.bookParcel(validRequest);

            assertThat(trackingNumber).isNotNull().startsWith("TPA");
            verify(parcelRepository, times(1)).save(any(Parcel.class));
        }

        @Test
        @DisplayName("Should throw exception when destination not found during booking")
        void shouldThrowWhenDestinationNotFoundDuringBooking() {
            when(destinationRepository.findByCode("CMB")).thenReturn(null);

            assertThatThrownBy(() -> parcelService.bookParcel(validRequest))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.DESTINATION_NOT_FOUND);
        }

        @Test
        @DisplayName("Should throw exception when train not found during booking")
        void shouldThrowWhenTrainNotFound() {
            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(trainRepository.findByTrainNumber("T001")).thenReturn(null);

            assertThatThrownBy(() -> parcelService.bookParcel(validRequest))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.TRAIN_NOT_FOUND);
        }

        @Test
        @DisplayName("Should throw exception for invalid NIC during booking")
        void shouldThrowForInvalidNic() {
            validRequest.setSenderNic("INVALID_NIC");

            assertThatThrownBy(() -> parcelService.bookParcel(validRequest))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_NIC);
        }

        @Test
        @DisplayName("Should throw exception for past delivery date")
        void shouldThrowForPastDeliveryDate() {
            validRequest.setDate(LocalDate.now().minusDays(1));

            assertThatThrownBy(() -> parcelService.bookParcel(validRequest))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.DATE_IN_PAST);
        }

        @Test
        @DisplayName("Should still succeed even when email sending fails")
        void shouldSucceedWhenEmailFails() throws Exception {
            when(destinationRepository.findByCode("CMB")).thenReturn(destination);
            when(trainRepository.findByTrainNumber("T001")).thenReturn(train);
            when(parcelTypeRepository.findByCode("STANDARD")).thenReturn(parcelType);
            when(priceConfigRepository.findByActiveTrue()).thenReturn(List.of(priceConfig));
            when(parcelRepository.save(any(Parcel.class))).thenAnswer(inv -> inv.getArgument(0));
            when(qrCodeService.generateParcelQRCodeContent(anyString())).thenReturn("QR_CONTENT");
            when(qrCodeService.generateQRCode(anyString(), anyInt(), anyInt()))
                    .thenReturn(new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB));
            doThrow(new RuntimeException("Mail server unreachable")).when(emailService)
                    .sendBookingConfirmation(any(), any(), any(), any(), any(), any(), any(), any(), any(Double.class), any());

            String trackingNumber = parcelService.bookParcel(validRequest);

            assertThat(trackingNumber).isNotNull().startsWith("TPA");
            verify(parcelRepository, times(1)).save(any(Parcel.class));
        }
    }

    // ───────────────────────── trackParcel ──────────────────────────

    @Nested
    @DisplayName("trackParcel")
    class TrackParcel {

        @Test
        @DisplayName("Should return tracking response for valid tracking number")
        void shouldReturnTrackingResponse() {
            Parcel parcel = Parcel.builder()
                    .trackingNumber("TPA123456")
                    .senderName("John Doe")
                    .senderMobile("0771234567")
                    .destination("CMB")
                    .status(ParcelStatus.PENDING)
                    .build();

            when(parcelRepository.findByTrackingNumber("TPA123456")).thenReturn(Optional.of(parcel));

            ParcelTrackingResponse response = parcelService.trackParcel("TPA123456");

            assertThat(response).isNotNull();
            assertThat(response.getTrackingNumber()).isEqualTo("TPA123456");
            assertThat(response.getStatus()).isEqualTo(ParcelStatus.PENDING);
        }

        @Test
        @DisplayName("Should throw exception when tracking number not found")
        void shouldThrowWhenTrackingNumberNotFound() {
            when(parcelRepository.findByTrackingNumber("INVALID")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> parcelService.trackParcel("INVALID"))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.TRACKING_NUMBER_NOT_FOUND);
        }
    }

    // ─────────────────────── getParcelTypeDetails ───────────────────

    @Nested
    @DisplayName("getParcelTypeDetails")
    class GetParcelTypeDetails {

        @Test
        @DisplayName("Should return list of active parcel types")
        void shouldReturnActiveParcelTypes() {
            when(parcelTypeRepository.findByActiveTrue()).thenReturn(List.of(parcelType));

            List<ParcelTypeResponse> responses = parcelService.getParcelTypeDetails();

            assertThat(responses).hasSize(1);
            assertThat(responses.get(0).getCode()).isEqualTo("STANDARD");
            assertThat(responses.get(0).isActive()).isTrue();
        }

        @Test
        @DisplayName("Should return empty list when no active parcel types")
        void shouldReturnEmptyListWhenNoActiveTypes() {
            when(parcelTypeRepository.findByActiveTrue()).thenReturn(Collections.emptyList());

            List<ParcelTypeResponse> responses = parcelService.getParcelTypeDetails();

            assertThat(responses).isEmpty();
        }
    }

    // ─────────────────── getParcelsBySenderNic ──────────────────────

    @Nested
    @DisplayName("getParcelsBySenderNic")
    class GetParcelsBySenderNic {

        @Test
        @DisplayName("Should return parcels for valid sender NIC")
        void shouldReturnParcelsForValidNic() {
            Parcel parcel = Parcel.builder()
                    .trackingNumber("TPA123456")
                    .senderNic("123456789V")
                    .status(ParcelStatus.PENDING)
                    .build();

            when(parcelRepository.findBySenderNicOrderByCreatedDateTimeDesc("123456789V"))
                    .thenReturn(List.of(parcel));

            List<ParcelTrackingResponse> responses = parcelService.getParcelsBySenderNic("123456789V");

            assertThat(responses).hasSize(1);
        }

        @Test
        @DisplayName("Should return empty list when no parcels for NIC")
        void shouldReturnEmptyListForNoMatchingNic() {
            when(parcelRepository.findBySenderNicOrderByCreatedDateTimeDesc("999999999V"))
                    .thenReturn(Collections.emptyList());

            List<ParcelTrackingResponse> responses = parcelService.getParcelsBySenderNic("999999999V");

            assertThat(responses).isEmpty();
        }
    }
}

