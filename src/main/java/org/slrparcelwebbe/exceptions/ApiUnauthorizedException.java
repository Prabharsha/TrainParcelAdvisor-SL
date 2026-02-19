package org.slrparcelwebbe.exceptions;

public class ApiUnauthorizedException extends Exception {
    public ApiUnauthorizedException(String message) {
        super(message);
    }

    public ApiUnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}