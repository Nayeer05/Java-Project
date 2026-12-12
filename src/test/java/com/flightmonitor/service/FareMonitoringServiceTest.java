package com.flightmonitor.service;

import com.flightmonitor.model.FareRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FareMonitoringServiceTest {

    // summarize() is pure - it only reads the List<FareRecord> passed in - so
    // nulls are safe for the DAOs/scraper this service would otherwise need.
    private final FareMonitoringService service = new FareMonitoringService(null, null, null, null);

    @Test
    void summarizesPriceHistoryCorrectly() {
        List<FareRecord> history = List.of(
                new FareRecord(1, 420.0),
                new FareRecord(1, 395.0),
                new FareRecord(1, 450.0),
                new FareRecord(1, 365.0));

        FareMonitoringService.PriceSummary summary = service.summarize(history);

        assertEquals(365.0, summary.current());
        assertEquals(365.0, summary.lowest());
        assertEquals(450.0, summary.highest());
        assertEquals((420.0 + 395.0 + 450.0 + 365.0) / 4.0, summary.average(), 0.001);
        assertEquals(365.0 - 420.0, summary.change(), 0.001);
    }

    @Test
    void returnsZeroesForEmptyHistory() {
        FareMonitoringService.PriceSummary summary = service.summarize(List.of());
        assertEquals(0, summary.current());
        assertEquals(0, summary.lowest());
        assertEquals(0, summary.highest());
    }
}
