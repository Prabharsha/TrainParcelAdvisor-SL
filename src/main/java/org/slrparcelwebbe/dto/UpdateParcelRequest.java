package org.slrparcelwebbe.dto;

import lombok.Data;
import org.slrparcelwebbe.enums.ParcelStatus;

@Data
public class UpdateParcelRequest {
    private ParcelStatus status;
    private Double totalCharge;
    private String remarks;
} 