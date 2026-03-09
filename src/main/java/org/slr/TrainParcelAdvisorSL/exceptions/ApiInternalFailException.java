package org.slr.TrainParcelAdvisorSL.exceptions;

public class ApiInternalFailException extends RuntimeException {
    public ApiInternalFailException(String message) {
        super(message);
    }
}
