package com.flightmonitor.util;

import com.flightmonitor.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilTest {

    @Test
    void rejectsEmptyAirportCode() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateAirportCode("", "Origin"));
    }

    @Test
    void rejectsNonThreeLetterAirportCode() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateAirportCode("DACC", "Origin"));
    }

    @Test
    void acceptsValidAirportCode() {
        assertDoesNotThrow(() -> ValidationUtil.validateAirportCode("DAC", "Origin"));
    }

    @Test
    void rejectsSameOriginAndDestination() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateRoute("DAC", "dac"));
    }

    @Test
    void rejectsPastTravelDate() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTravelDate(LocalDate.now().minusDays(1)));
    }

    @Test
    void acceptsFutureTravelDate() {
        assertDoesNotThrow(() -> ValidationUtil.validateTravelDate(LocalDate.now().plusDays(1)));
    }

    @Test
    void rejectsInvalidPassengerCount() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassengers(0));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassengers(10));
    }

    @Test
    void rejectsNegativeBudget() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateBudget(-1));
    }

    @Test
    void rejectsNonPositiveTargetPrice() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTargetPrice(0));
    }

    @Test
    void rejectsShortUsername() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateUsername("ab"));
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassword("short"));
    }
}
