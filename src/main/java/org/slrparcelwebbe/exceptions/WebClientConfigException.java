package org.slrparcelwebbe.exceptions;


import lombok.Getter;

@Getter
public class WebClientConfigException extends RuntimeException{

    private final String message;
    private final Throwable cause;

    public WebClientConfigException(String message, Throwable cause) {
        this.message = message;
        this.cause = cause;
    }
}
