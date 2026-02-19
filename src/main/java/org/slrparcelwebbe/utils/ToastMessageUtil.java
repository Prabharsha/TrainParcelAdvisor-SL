package org.slrparcelwebbe.utils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Utility class for standardized toast messages across the application.
 * Green for success (200) responses, red for others.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToastMessageUtil {
    private String message;
    private String type; // "success" or "error"
    
    /**
     * Creates a success toast message (green)
     * @param message The message to display
     * @return ToastMessageUtil with success type
     */
    public static ToastMessageUtil success(String message) {
        return ToastMessageUtil.builder()
                .message(message)
                .type("success")
                .build();
    }
    
    /**
     * Creates an error toast message (red)
     * @param message The message to display
     * @return ToastMessageUtil with error type
     */
    public static ToastMessageUtil error(String message) {
        return ToastMessageUtil.builder()
                .message(message)
                .type("error")
                .build();
    }
    
    /**
     * Creates a toast message based on the response code
     * @param code The response code
     * @param message The message to display
     * @return ToastMessageUtil with appropriate type
     */
    public static ToastMessageUtil fromResponseCode(int code, String message) {
        if (code == ResponseUtil.SUCCESS_CODE) {
            return success(message);
        } else {
            return error(message);
        }
    }
} 