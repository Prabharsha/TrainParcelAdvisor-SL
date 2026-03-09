package org.slr.TrainParcelAdvisorSL.models.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slr.TrainParcelAdvisorSL.utils.ResponseUtil;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DefaultResponse {
    private int statusCode;
    private String title;
    private String message;
    private Object data;

    public static DefaultResponse success(String message, Object data) {
        return DefaultResponse.builder()
                .statusCode(ResponseUtil.SUCCESS_CODE)
                .title(ResponseUtil.SUCCESS)
                .message(message)
                .data(data)
                .build();
    }

    public static DefaultResponse success(Object data) {
        return DefaultResponse.builder()
                .statusCode(ResponseUtil.SUCCESS_CODE)
                .title(ResponseUtil.SUCCESS)
                .message(ResponseUtil.SUCCESS)
                .data(data)
                .build();
    }

    public static DefaultResponse success(String message) {
        return DefaultResponse.builder()
                .statusCode(ResponseUtil.SUCCESS_CODE)
                .title(ResponseUtil.SUCCESS)
                .message(message)
                .build();
    }

    public static DefaultResponse error(String message) {
        return DefaultResponse.builder()
                .statusCode(ResponseUtil.FAILED_CODE)
                .title(ResponseUtil.FAILED)
                .message(message)
                .build();
    }

    public static DefaultResponse error(String message, Object data) {
        return DefaultResponse.builder()
                .statusCode(ResponseUtil.FAILED_CODE)
                .title(ResponseUtil.FAILED)
                .message(message)
                .data(data)
                .build();
    }

    public static DefaultResponse internalServerError(String message) {
        return DefaultResponse.builder()
                .statusCode(ResponseUtil.INTERNAL_SERVER_ERROR_CODE)
                .title(ResponseUtil.INTERNAL_SERVER_ERROR)
                .message(message)
                .build();
    }
}
