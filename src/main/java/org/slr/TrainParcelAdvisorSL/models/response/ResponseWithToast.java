package org.slr.TrainParcelAdvisorSL.models.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseWithToast {
    private int statusCode;
    private String title;
    private String message;
    private Object data;
    private String toastType;
    private String toastMessage;
}
