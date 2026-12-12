package com.flightmonitor.exception;

/** Thrown for login/registration failures (bad credentials, duplicate username, etc.). */
public class AuthenticationException extends ApplicationException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
