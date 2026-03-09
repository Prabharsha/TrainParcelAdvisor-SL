package org.slr.TrainParcelAdvisorSL.models.request.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.enums.BookingStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTicketStatusRequest {
    private BookingStatus status;
    private String updatedBy;
    private String remarks;
}

