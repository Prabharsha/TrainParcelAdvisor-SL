package org.slr.TrainParcelAdvisorSL.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slr.TrainParcelAdvisorSL.entities.Train;
import org.slr.TrainParcelAdvisorSL.exceptions.ResourceNotFoundException;
import org.slr.TrainParcelAdvisorSL.models.request.admin.TrainRequest;
import org.slr.TrainParcelAdvisorSL.models.response.user.TrainListResponse;
import org.slr.TrainParcelAdvisorSL.repository.TrainRepository;
import org.slr.TrainParcelAdvisorSL.service.impl.TrainServiceImpl;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TrainService Unit Tests")
class TrainServiceTest {

    @Mock
    private TrainRepository trainRepository;

    @InjectMocks
    private TrainServiceImpl trainService;

    private Train sampleTrain;
    private TrainRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleTrain = Train.builder()
                .id(1L)
                .trainNumber("T001")
                .name("Intercity Express")
                .departureTime(LocalTime.of(6, 0))
                .arrivalTime(LocalTime.of(10, 0))
                .departureStation("KDY")
                .destinationStation("CMB")
                .active(true)
                .build();

        sampleRequest = new TrainRequest("T001", "Intercity Express",
                LocalTime.of(6, 0), LocalTime.of(10, 0),
                "KDY", "CMB", true);
    }

    // ──────────────────────── getTrainList ──────────────────────────

    @Nested
    @DisplayName("getTrainList")
    class GetTrainList {

        @Test
        @DisplayName("Should return list of active trains")
        void shouldReturnActiveTrains() {
            when(trainRepository.findByActiveTrue()).thenReturn(List.of(sampleTrain));

            List<TrainListResponse> result = trainService.getTrainList();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getTrainNumber()).isEqualTo("T001");
            assertThat(result.get(0).getName()).isEqualTo("Intercity Express");
        }

        @Test
        @DisplayName("Should return empty list when no active trains")
        void shouldReturnEmptyListWhenNoActiveTrains() {
            when(trainRepository.findByActiveTrue()).thenReturn(Collections.emptyList());

            List<TrainListResponse> result = trainService.getTrainList();

            assertThat(result).isEmpty();
        }
    }

    // ──────────────────────────── addTrain ──────────────────────────

    @Nested
    @DisplayName("addTrain")
    class AddTrain {

        @Test
        @DisplayName("Should add a new train and return response")
        void shouldAddTrainSuccessfully() {
            when(trainRepository.save(any(Train.class))).thenReturn(sampleTrain);

            TrainListResponse result = trainService.addTrain(sampleRequest);

            assertThat(result).isNotNull();
            assertThat(result.getTrainNumber()).isEqualTo("T001");
            assertThat(result.getDepartureStation()).isEqualTo("KDY");
            verify(trainRepository, times(1)).save(any(Train.class));
        }

        @Test
        @DisplayName("Should default active to true when not specified")
        void shouldDefaultActiveToTrue() {
            sampleRequest.setActive(null);
            when(trainRepository.save(any(Train.class))).thenReturn(sampleTrain);

            TrainListResponse result = trainService.addTrain(sampleRequest);

            assertThat(result.isActive()).isTrue();
        }
    }

    // ─────────────────────────── updateTrain ────────────────────────

    @Nested
    @DisplayName("updateTrain")
    class UpdateTrain {

        @Test
        @DisplayName("Should update train details successfully")
        void shouldUpdateTrainSuccessfully() {
            TrainRequest updateRequest = new TrainRequest("T001-UPDATED", "Express Plus",
                    LocalTime.of(7, 0), LocalTime.of(11, 0), "KDY", "CMB", true);

            when(trainRepository.findById(1L)).thenReturn(Optional.of(sampleTrain));
            when(trainRepository.save(any(Train.class))).thenReturn(sampleTrain);

            TrainListResponse result = trainService.updateTrain(1L, updateRequest);

            assertThat(result).isNotNull();
            verify(trainRepository, times(1)).save(any(Train.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when train not found")
        void shouldThrowWhenTrainNotFound() {
            when(trainRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> trainService.updateTrain(999L, sampleRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Train not found");
        }
    }

    // ─────────────────────── changeTrainStatus ──────────────────────

    @Nested
    @DisplayName("changeTrainStatus")
    class ChangeTrainStatus {

        @Test
        @DisplayName("Should deactivate train")
        void shouldDeactivateTrain() {
            when(trainRepository.findById(1L)).thenReturn(Optional.of(sampleTrain));
            when(trainRepository.save(any(Train.class))).thenReturn(sampleTrain);

            TrainListResponse result = trainService.changeTrainStatus(1L, false);

            assertThat(sampleTrain.isActive()).isFalse();
            verify(trainRepository).save(sampleTrain);
        }

        @Test
        @DisplayName("Should activate train")
        void shouldActivateTrain() {
            sampleTrain.setActive(false);
            when(trainRepository.findById(1L)).thenReturn(Optional.of(sampleTrain));
            when(trainRepository.save(any(Train.class))).thenReturn(sampleTrain);

            trainService.changeTrainStatus(1L, true);

            assertThat(sampleTrain.isActive()).isTrue();
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when train not found")
        void shouldThrowWhenTrainNotFound() {
            when(trainRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> trainService.changeTrainStatus(99L, false))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ─────────────────────────── deleteTrain ────────────────────────

    @Nested
    @DisplayName("deleteTrain")
    class DeleteTrain {

        @Test
        @DisplayName("Should delete train by id")
        void shouldDeleteTrainSuccessfully() {
            when(trainRepository.existsById(1L)).thenReturn(true);
            doNothing().when(trainRepository).deleteById(1L);

            assertThatCode(() -> trainService.deleteTrain(1L)).doesNotThrowAnyException();
            verify(trainRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when train not found")
        void shouldThrowWhenTrainNotFound() {
            when(trainRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> trainService.deleteTrain(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Train not found");
        }
    }
}

