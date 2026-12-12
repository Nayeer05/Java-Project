package com.flightmonitor.exception;

/** Thrown when a database operation (connection, query, update) fails. */
public class DatabaseException extends ApplicationException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
