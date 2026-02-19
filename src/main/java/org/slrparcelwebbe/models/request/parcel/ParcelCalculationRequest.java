package org.slrparcelwebbe.models.request.parcel;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelCalculationRequest {
    @NotBlank(message = "Destination is required")
    private String destination;
    
    @NotBlank(message = "Parcel type is required")
    private String parcelType;
    
    @NotNull(message = "Number of parcels is required")
    @Min(value = 1, message = "Number of parcels must be at least 1")
    private Integer numberOfParcels;
    
    @NotNull(message = "Weight is required")
    @Min(value = 0, message = "Weight must be greater than 0")
    private Double weightInKg;
} 