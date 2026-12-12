package com.flightmonitor.service;

import com.flightmonitor.model.FareRecord;
import com.flightmonitor.model.PriceAlert;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertServiceTest {

    // checkAlert() is pure - it doesn't touch PriceAlertDAO - so null is safe here.
    private final AlertService service = new AlertService(null);

    @Test
    void firesWhenNewPriceDropsBelowTarget() {
        PriceAlert alert = new PriceAlert(1, 350.0);
        FareRecord newRecord = new FareRecord(1, 340.0);

        String message = service.checkAlert(alert, newRecord, 410.0);

        assertNotNull(message);
        assertTrue(message.contains("340.00"));
        assertTrue(message.contains("350.00"));
    }

    @Test
    void doesNotFireWhenPriceIsStillAboveTarget() {
        PriceAlert alert = new PriceAlert(1, 350.0);
        FareRecord newRecord = new FareRecord(1, 360.0);

        assertNull(service.checkAlert(alert, newRecord, 410.0));
    }

    @Test
    void doesNotFireWhenAlertIsInactive() {
        PriceAlert inactiveAlert = new PriceAlert(1, 1, 350.0, false, LocalDateTime.now());
        FareRecord newRecord = new FareRecord(1, 300.0);

        assertNull(service.checkAlert(inactiveAlert, newRecord, 410.0));
    }
}
