package org.slrparcelwebbe.models.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slrparcelwebbe.utils.ToastMessageUtil;

/**
 * Response wrapper that includes both the standard response and a toast message
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseWithToast<T> {
    private DefaultResponse response;
    private ToastMessageUtil toast;
    
    /**
     * Creates a success response with a green toast message
     * @param title The response title
     * @param message The response message
     * @param data The response data
     * @return ResponseWithToast with success response and green toast
     */
    public static <T> ResponseWithToast<T> success(String title, String message, T data) {
        DefaultResponse response = DefaultResponse.success(title, message, data);
        ToastMessageUtil toast = ToastMessageUtil.success(message);
        return ResponseWithToast.<T>builder()
                .response(response)
                .toast(toast)
                .build();
    }
    
    /**
     * Creates an error response with a red toast message
     * @param title The response title
     * @param message The response message
     * @param data The response data
     * @return ResponseWithToast with error response and red toast
     */
    public static <T> ResponseWithToast<T> error(String title, String message, T data) {
        DefaultResponse response = DefaultResponse.error(title, message, data);
        ToastMessageUtil toast = ToastMessageUtil.error(message);
        return ResponseWithToast.<T>builder()
                .response(response)
                .toast(toast)
                .build();
    }
    
    /**
     * Creates an internal server error response with a red toast message
     * @param title The response title
     * @param message The response message
     * @param data The response data
     * @return ResponseWithToast with internal server error response and red toast
     */
    public static <T> ResponseWithToast<T> internalServerError(String title, String message, T data) {
        DefaultResponse response = DefaultResponse.internalServerError(title, message, data);
        ToastMessageUtil toast = ToastMessageUtil.error(message);
        return ResponseWithToast.<T>builder()
                .response(response)
                .toast(toast)
                .build();
    }
} 