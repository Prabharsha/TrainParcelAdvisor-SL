package org.slrparcelwebbe.exceptions;

public class CoreBankResponseException extends RuntimeException {
    public CoreBankResponseException(String message) {
        super(message);
    }

    public CoreBankResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
