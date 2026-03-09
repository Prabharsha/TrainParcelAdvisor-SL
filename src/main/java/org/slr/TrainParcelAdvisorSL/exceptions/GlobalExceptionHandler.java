package org.slr.TrainParcelAdvisorSL.exceptions;

import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.logging.Level;
import java.util.logging.Logger;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @ExceptionHandler(ApiBadRequestException.class)
    public ResponseEntity<DefaultResponse> handleBadRequest(ApiBadRequestException ex) {
        LOGGER.log(Level.WARNING, "Bad request: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(DefaultResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<DefaultResponse> handleNotFound(ResourceNotFoundException ex) {
        LOGGER.log(Level.WARNING, "Resource not found: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(DefaultResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<DefaultResponse> handleGenericException(Exception ex) {
        LOGGER.log(Level.SEVERE, "Unhandled exception: " + ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(DefaultResponse.internalServerError("An unexpected error occurred. Please try again later."));
    }
}
