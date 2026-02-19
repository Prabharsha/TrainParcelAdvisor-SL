package org.slrparcelwebbe.exceptions;

public class UserSessionExpiredException extends RuntimeException {
    public UserSessionExpiredException(String message) {
        super(message);
    }
}
