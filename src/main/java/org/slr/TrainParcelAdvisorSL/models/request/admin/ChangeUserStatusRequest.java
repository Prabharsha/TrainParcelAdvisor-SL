package org.slr.TrainParcelAdvisorSL.models.request.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeUserStatusRequest {
    private Long userId;
    private String status;
}
