package org.slr.TrainParcelAdvisorSL.exceptions;

public class ApiUnauthorizedException extends RuntimeException {
    public ApiUnauthorizedException(String message) {
        super(message);
    }
}
