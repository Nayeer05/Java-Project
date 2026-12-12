package com.flightmonitor.util;

import com.flightmonitor.exception.ValidationException;

import java.time.LocalDate;

/** Centralizes all input-validation rules so services don't repeat them. */
public final class ValidationUtil {

    private ValidationUtil() {
        // static utility class - no instances
    }

    public static void validateAirportCode(String code, String fieldName) throws ValidationException {
        if (code == null || code.isBlank()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }
        if (!code.trim().matches("[A-Za-z]{3}")) {
            throw new ValidationException(fieldName + " must be a 3-letter airport code, got: " + code);
        }
    }

    public static void validateRoute(String origin, String destination) throws ValidationException {
        validateAirportCode(origin, "Origin");
        validateAirportCode(destination, "Destination");
        if (origin.equalsIgnoreCase(destination)) {
            throw new ValidationException("Origin and destination cannot be the same");
        }
    }

    public static void validateTravelDate(LocalDate date) throws ValidationException {
        if (date == null) {
            throw new ValidationException("Travel date is required");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Travel date cannot be in the past");
        }
    }

    public static void validatePassengers(int passengers) throws ValidationException {
        if (passengers < 1 || passengers > 9) {
            throw new ValidationException("Number of passengers must be between 1 and 9");
        }
    }

    public static void validateBudget(double budget) throws ValidationException {
        if (budget < 0) {
            throw new ValidationException("Budget cannot be negative");
        }
    }

    public static void validateTargetPrice(double targetPrice) throws ValidationException {
        if (targetPrice <= 0) {
            throw new ValidationException("Target price must be greater than zero");
        }
    }

    public static void validateUsername(String username) throws ValidationException {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username cannot be empty");
        }
        if (username.length() < 3 || username.length() > 30) {
            throw new ValidationException("Username must be between 3 and 30 characters");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
    }
}
