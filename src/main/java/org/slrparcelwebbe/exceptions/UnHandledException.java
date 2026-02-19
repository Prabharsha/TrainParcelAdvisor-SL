package org.slrparcelwebbe.exceptions;

import lombok.Getter;

@Getter
public class UnHandledException extends Exception {

    private final String message;

    public UnHandledException(String message) {
        this.message = message;
    }
}
