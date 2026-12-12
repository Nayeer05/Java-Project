package com.flightmonitor.service;

import com.flightmonitor.dao.FareHistoryDAO;
import com.flightmonitor.dao.FlightDAO;
import com.flightmonitor.dao.MonitoringDAO;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.FareRecord;
import com.flightmonitor.model.Flight;
import com.flightmonitor.model.MonitoredFlight;
import com.flightmonitor.scraper.FlightScraper;
import com.flightmonitor.scraper.ScrapingException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Handles adding a flight to monitoring and periodically re-scraping its
 * route to record a fresh price point in fare_history.
 */
public class FareMonitoringService {

    private final MonitoringDAO monitoringDAO;
    private final FareHistoryDAO fareHistoryDAO;
    private final FlightDAO flightDAO;
    private final FlightScraper scraper;

    public FareMonitoringService(MonitoringDAO monitoringDAO, FareHistoryDAO fareHistoryDAO,
                                  FlightDAO flightDAO, FlightScraper scraper) {
        this.monitoringDAO = monitoringDAO;
        this.fareHistoryDAO = fareHistoryDAO;
        this.flightDAO = flightDAO;
        this.scraper = scraper;
    }

    public MonitoredFlight monitorFlight(int userId, Flight flight) throws DatabaseException {
        MonitoredFlight monitored = monitoringDAO.insert(new MonitoredFlight(userId, flight.getId()));
        fareHistoryDAO.insert(new FareRecord(monitored.getId(), flight.getPrice()));
        return monitored;
    }

    /**
     * Re-scrapes the monitored flight's route and, if a listing with the same
     * flight number is still found, records a new fare_history row.
     */
    public Optional<FareRecord> refreshPrice(MonitoredFlight monitored) throws DatabaseException, ScrapingException {
        Optional<Flight> originalFlight = flightDAO.findById(monitored.getFlightId());
        if (originalFlight.isEmpty()) {
            return Optional.empty();
        }
        Flight original = originalFlight.get();

        List<Flight> freshResults = scraper.searchFlights(
                original.getOrigin(), original.getDestination(), LocalDate.now().plusDays(30));

        for (Flight candidate : freshResults) {
            if (candidate.getFlightNumber().equals(original.getFlightNumber())) {
                FareRecord record = fareHistoryDAO.insert(new FareRecord(monitored.getId(), candidate.getPrice()));
                return Optional.of(record);
            }
        }
        return Optional.empty();
    }

    public PriceSummary summarize(List<FareRecord> history) {
        if (history.isEmpty()) {
            return new PriceSummary(0, 0, 0, 0, 0, 0);
        }
        double current = history.get(history.size() - 1).getPrice();
        double first = history.get(0).getPrice();
        double lowest = history.stream().mapToDouble(FareRecord::getPrice).min().orElse(0);
        double highest = history.stream().mapToDouble(FareRecord::getPrice).max().orElse(0);
        double average = history.stream().mapToDouble(FareRecord::getPrice).average().orElse(0);
        double change = current - first;
        double percentChange = first == 0 ? 0 : (change / first) * 100.0;
        return new PriceSummary(current, lowest, highest, average, change, percentChange);
    }

    /** Aggregated stats shown on the Fare History page. */
    public record PriceSummary(double current, double lowest, double highest,
                                double average, double change, double percentChange) {}
}
