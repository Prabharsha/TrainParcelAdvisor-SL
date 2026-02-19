package org.slrparcelwebbe.models.response.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassAvailability {
    private String className;
    private Integer availableSeats;
    private Integer totalSeats;
    private Double price;
    private boolean available;
}
