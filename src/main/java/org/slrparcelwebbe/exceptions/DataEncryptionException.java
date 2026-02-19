package org.slrparcelwebbe.exceptions;

public class DataEncryptionException extends RuntimeException{
    public DataEncryptionException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataEncryptionException(String message) {
        super(message);
    }
}
