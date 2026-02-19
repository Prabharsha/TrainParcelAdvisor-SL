package org.slrparcelwebbe.exceptions;

import lombok.Getter;

@Getter
public class CoreAPIFailureException extends Exception {

    private final String message;

    public CoreAPIFailureException(String message) {
        this.message = message;
    }
}