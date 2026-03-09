package org.slr.TrainParcelAdvisorSL.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slr.TrainParcelAdvisorSL.entities.Destination;
import org.slr.TrainParcelAdvisorSL.exceptions.ResourceNotFoundException;
import org.slr.TrainParcelAdvisorSL.models.request.admin.StationRequest;
import org.slr.TrainParcelAdvisorSL.models.response.admin.StationResponse;
import org.slr.TrainParcelAdvisorSL.models.response.user.DestinationListResponse;
import org.slr.TrainParcelAdvisorSL.repository.DestinationRepository;
import org.slr.TrainParcelAdvisorSL.service.impl.DestinationServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DestinationService Unit Tests")
class DestinationServiceTest {

    @Mock
    private DestinationRepository destinationRepository;

    @InjectMocks
    private DestinationServiceImpl destinationService;

    private Destination sampleDestination;
    private StationRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleDestination = Destination.builder()
                .id(1L)
                .code("CMB")
                .name("Colombo")
                .distanceMultiplier(1.5)
                .description("Capital city")
                .active(true)
                .build();

        sampleRequest = new StationRequest("CMB", "Colombo", 1.5, "Capital city", true);
    }

    // ───────────────────────── getDestinationList ───────────────────

    @Nested
    @DisplayName("getDestinationList")
    class GetDestinationList {

        @Test
        @DisplayName("Should return list of active destinations")
        void shouldReturnActiveDestinations() {
            when(destinationRepository.findByActiveTrue()).thenReturn(List.of(sampleDestination));

            List<DestinationListResponse> result = destinationService.getDestinationList();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCode()).isEqualTo("CMB");
            assertThat(result.get(0).getName()).isEqualTo("Colombo");
            assertThat(result.get(0).getDistanceMultiplier()).isEqualTo(1.5);
        }

        @Test
        @DisplayName("Should return empty list when no active destinations")
        void shouldReturnEmptyList() {
            when(destinationRepository.findByActiveTrue()).thenReturn(Collections.emptyList());

            List<DestinationListResponse> result = destinationService.getDestinationList();

            assertThat(result).isEmpty();
        }
    }

    // ──────────────────────────── addStation ────────────────────────

    @Nested
    @DisplayName("addStation")
    class AddStation {

        @Test
        @DisplayName("Should add station and return response")
        void shouldAddStationSuccessfully() {
            when(destinationRepository.save(any(Destination.class))).thenReturn(sampleDestination);

            StationResponse result = destinationService.addStation(sampleRequest);

            assertThat(result).isNotNull();
            assertThat(result.getCode()).isEqualTo("CMB");
            assertThat(result.getName()).isEqualTo("Colombo");
            assertThat(result.getDistanceMultiplier()).isEqualTo(1.5);
            verify(destinationRepository, times(1)).save(any(Destination.class));
        }
    }

    // ────────────────────────── updateStation ───────────────────────

    @Nested
    @DisplayName("updateStation")
    class UpdateStation {

        @Test
        @DisplayName("Should update station details successfully")
        void shouldUpdateStationSuccessfully() {
            StationRequest updateRequest = new StationRequest("KDY", "Kandy", 2.0, "Hill capital", true);
            when(destinationRepository.findById(1L)).thenReturn(Optional.of(sampleDestination));
            when(destinationRepository.save(any(Destination.class))).thenReturn(sampleDestination);

            StationResponse result = destinationService.updateStation(1L, updateRequest);

            assertThat(result).isNotNull();
            verify(destinationRepository).save(any(Destination.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when station not found")
        void shouldThrowWhenStationNotFound() {
            when(destinationRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> destinationService.updateStation(999L, sampleRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Station not found");
        }
    }

    // ────────────────────────── changeStationStatus ─────────────────

    @Nested
    @DisplayName("changeStationStatus")
    class ChangeStationStatus {

        @Test
        @DisplayName("Should deactivate station")
        void shouldDeactivateStation() {
            when(destinationRepository.findById(1L)).thenReturn(Optional.of(sampleDestination));
            when(destinationRepository.save(any(Destination.class))).thenReturn(sampleDestination);

            destinationService.changeStationStatus(1L, false);

            assertThat(sampleDestination.isActive()).isFalse();
        }

        @Test
        @DisplayName("Should activate station")
        void shouldActivateStation() {
            sampleDestination.setActive(false);
            when(destinationRepository.findById(1L)).thenReturn(Optional.of(sampleDestination));
            when(destinationRepository.save(any(Destination.class))).thenReturn(sampleDestination);

            destinationService.changeStationStatus(1L, true);

            assertThat(sampleDestination.isActive()).isTrue();
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when station not found")
        void shouldThrowWhenStationNotFound() {
            when(destinationRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> destinationService.changeStationStatus(99L, false))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ────────────────────────── deleteStation ───────────────────────

    @Nested
    @DisplayName("deleteStation")
    class DeleteStation {

        @Test
        @DisplayName("Should delete station by id")
        void shouldDeleteStationSuccessfully() {
            when(destinationRepository.existsById(1L)).thenReturn(true);
            doNothing().when(destinationRepository).deleteById(1L);

            assertThatCode(() -> destinationService.deleteStation(1L)).doesNotThrowAnyException();
            verify(destinationRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when station not found")
        void shouldThrowWhenStationNotFound() {
            when(destinationRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> destinationService.deleteStation(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Station not found");
        }
    }
}

