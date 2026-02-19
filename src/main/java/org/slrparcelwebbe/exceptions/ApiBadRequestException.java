package org.slrparcelwebbe.exceptions;
public class ApiBadRequestException extends RuntimeException {
    public ApiBadRequestException(String message, Throwable cause) {
        super(message, cause);
    }

    public ApiBadRequestException(String message) {
        super(message);
    }
}
