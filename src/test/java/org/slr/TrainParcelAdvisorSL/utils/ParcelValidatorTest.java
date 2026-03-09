package org.slr.TrainParcelAdvisorSL.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slr.TrainParcelAdvisorSL.exceptions.ApiBadRequestException;
import org.slr.TrainParcelAdvisorSL.models.request.parcel.ParcelBookingRequest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ParcelValidator Unit Tests")
class ParcelValidatorTest {

    // ─────────────────────────── Weight ────────────────────────────

    @Nested
    @DisplayName("validateWeight")
    class ValidateWeight {

        @Test
        @DisplayName("Should pass for valid weight 1.0 kg")
        void shouldPassForValidWeight() {
            assertThatCode(() -> ParcelValidator.validateWeight(1.0)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for maximum allowed weight 50 kg")
        void shouldPassForMaxWeight() {
            assertThatCode(() -> ParcelValidator.validateWeight(50.0)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null weight")
        void shouldThrowForNullWeight() {
            assertThatThrownBy(() -> ParcelValidator.validateWeight(null))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_WEIGHT);
        }

        @Test
        @DisplayName("Should throw exception for zero weight")
        void shouldThrowForZeroWeight() {
            assertThatThrownBy(() -> ParcelValidator.validateWeight(0.0))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_WEIGHT);
        }

        @Test
        @DisplayName("Should throw exception for negative weight")
        void shouldThrowForNegativeWeight() {
            assertThatThrownBy(() -> ParcelValidator.validateWeight(-5.0))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_WEIGHT);
        }

        @Test
        @DisplayName("Should throw exception when weight exceeds 50 kg")
        void shouldThrowWhenWeightExceedsLimit() {
            assertThatThrownBy(() -> ParcelValidator.validateWeight(51.0))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.WEIGHT_EXCEEDS_LIMIT);
        }
    }

    // ─────────────────────── Number of Parcels ──────────────────────

    @Nested
    @DisplayName("validateNumberOfParcels")
    class ValidateNumberOfParcels {

        @Test
        @DisplayName("Should pass for valid parcel count 1")
        void shouldPassForValidCount() {
            assertThatCode(() -> ParcelValidator.validateNumberOfParcels(1)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for maximum allowed count 10")
        void shouldPassForMaxCount() {
            assertThatCode(() -> ParcelValidator.validateNumberOfParcels(10)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null count")
        void shouldThrowForNullCount() {
            assertThatThrownBy(() -> ParcelValidator.validateNumberOfParcels(null))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_PARCEL_COUNT);
        }

        @Test
        @DisplayName("Should throw exception for zero count")
        void shouldThrowForZeroCount() {
            assertThatThrownBy(() -> ParcelValidator.validateNumberOfParcels(0))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_PARCEL_COUNT);
        }

        @Test
        @DisplayName("Should throw exception for negative count")
        void shouldThrowForNegativeCount() {
            assertThatThrownBy(() -> ParcelValidator.validateNumberOfParcels(-1))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_PARCEL_COUNT);
        }

        @Test
        @DisplayName("Should throw exception when count exceeds 10")
        void shouldThrowWhenCountExceedsLimit() {
            assertThatThrownBy(() -> ParcelValidator.validateNumberOfParcels(11))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.PARCEL_COUNT_EXCEEDS_LIMIT);
        }
    }

    // ───────────────────────── Mobile Number ────────────────────────

    @Nested
    @DisplayName("validateMobileNumber")
    class ValidateMobileNumber {

        @ParameterizedTest(name = "Valid mobile: {0}")
        @ValueSource(strings = {"0771234567", "+94771234567", "0711234567", "0721234567"})
        @DisplayName("Should pass for valid Sri Lankan mobile numbers")
        void shouldPassForValidMobile(String mobile) {
            assertThatCode(() -> ParcelValidator.validateMobileNumber(mobile)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null mobile")
        void shouldThrowForNullMobile() {
            assertThatThrownBy(() -> ParcelValidator.validateMobileNumber(null))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_MOBILE);
        }

        @ParameterizedTest(name = "Invalid mobile: {0}")
        @ValueSource(strings = {"12345", "abcdefghij", "077123456789", "+1234567890123"})
        @DisplayName("Should throw exception for invalid mobile formats")
        void shouldThrowForInvalidMobile(String mobile) {
            assertThatThrownBy(() -> ParcelValidator.validateMobileNumber(mobile))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_MOBILE);
        }
    }

    // ─────────────────────────── NIC ────────────────────────────────

    @Nested
    @DisplayName("validateNic")
    class ValidateNic {

        @ParameterizedTest(name = "Valid NIC: {0}")
        @ValueSource(strings = {"123456789V", "123456789v", "123456789X", "123456789x", "200012345678"})
        @DisplayName("Should pass for valid NIC formats")
        void shouldPassForValidNic(String nic) {
            assertThatCode(() -> ParcelValidator.validateNic(nic)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null NIC")
        void shouldThrowForNullNic() {
            assertThatThrownBy(() -> ParcelValidator.validateNic(null))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_NIC);
        }

        @ParameterizedTest(name = "Invalid NIC: {0}")
        @ValueSource(strings = {"1234", "ABCDEFGHI", "12345678", "1234567890123"})
        @DisplayName("Should throw exception for invalid NIC formats")
        void shouldThrowForInvalidNic(String nic) {
            assertThatThrownBy(() -> ParcelValidator.validateNic(nic))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_NIC);
        }
    }

    // ─────────────────────── Delivery Date ──────────────────────────

    @Nested
    @DisplayName("validateDeliveryDate")
    class ValidateDeliveryDate {

        @Test
        @DisplayName("Should pass for future date")
        void shouldPassForFutureDate() {
            assertThatCode(() -> ParcelValidator.validateDeliveryDate(LocalDate.now().plusDays(1)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null date")
        void shouldThrowForNullDate() {
            assertThatThrownBy(() -> ParcelValidator.validateDeliveryDate(null))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.INVALID_DATE);
        }

        @Test
        @DisplayName("Should throw exception for past date")
        void shouldThrowForPastDate() {
            assertThatThrownBy(() -> ParcelValidator.validateDeliveryDate(LocalDate.now().minusDays(1)))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.DATE_IN_PAST);
        }

        @Test
        @DisplayName("Should throw exception for today's date")
        void shouldThrowForTodayDate() {
            assertThatThrownBy(() -> ParcelValidator.validateDeliveryDate(LocalDate.now()))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.DATE_IN_PAST);
        }
    }

    // ──────────────────────── Sender Details ────────────────────────

    @Nested
    @DisplayName("validateSenderDetails")
    class ValidateSenderDetails {

        @Test
        @DisplayName("Should pass for valid sender name")
        void shouldPassForValidSenderName() {
            ParcelBookingRequest request = ParcelBookingRequest.builder().senderName("John Doe").build();
            assertThatCode(() -> ParcelValidator.validateSenderDetails(request)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null sender name")
        void shouldThrowForNullSenderName() {
            ParcelBookingRequest request = ParcelBookingRequest.builder().senderName(null).build();
            assertThatThrownBy(() -> ParcelValidator.validateSenderDetails(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.SENDER_NAME_REQUIRED);
        }

        @Test
        @DisplayName("Should throw exception for blank sender name")
        void shouldThrowForBlankSenderName() {
            ParcelBookingRequest request = ParcelBookingRequest.builder().senderName("   ").build();
            assertThatThrownBy(() -> ParcelValidator.validateSenderDetails(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.SENDER_NAME_REQUIRED);
        }
    }

    // ─────────────────────── Receiver Details ───────────────────────

    @Nested
    @DisplayName("validateReceiverDetails")
    class ValidateReceiverDetails {

        @Test
        @DisplayName("Should pass for valid receiver name")
        void shouldPassForValidReceiverName() {
            ParcelBookingRequest request = ParcelBookingRequest.builder().receiverName("Jane Doe").build();
            assertThatCode(() -> ParcelValidator.validateReceiverDetails(request)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw exception for null receiver name")
        void shouldThrowForNullReceiverName() {
            ParcelBookingRequest request = ParcelBookingRequest.builder().receiverName(null).build();
            assertThatThrownBy(() -> ParcelValidator.validateReceiverDetails(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.RECEIVER_NAME_REQUIRED);
        }

        @Test
        @DisplayName("Should throw exception for blank receiver name")
        void shouldThrowForBlankReceiverName() {
            ParcelBookingRequest request = ParcelBookingRequest.builder().receiverName("").build();
            assertThatThrownBy(() -> ParcelValidator.validateReceiverDetails(request))
                    .isInstanceOf(ApiBadRequestException.class)
                    .hasMessage(ParcelErrorMessages.RECEIVER_NAME_REQUIRED);
        }
    }
}

