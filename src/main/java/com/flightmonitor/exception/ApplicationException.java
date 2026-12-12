package com.flightmonitor.exception;

/**
 * Base class for all checked exceptions raised by the Flight Fare Monitor
 * application. Concrete subclasses narrow the failure to a specific layer
 * (database, authentication, validation, scraping) so callers can catch
 * precisely the failure they know how to handle.
 */
public class ApplicationException extends Exception {

    public ApplicationException(String message) {
        super(message);
    }

    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
