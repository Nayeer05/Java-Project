package com.flightmonitor.exception;

/** Thrown when user-supplied input fails validation (bad dates, empty fields, etc.). */
public class ValidationException extends ApplicationException {

    public ValidationException(String message) {
        super(message);
    }
}
