package com.flightmonitor.service;

import com.flightmonitor.dao.FlightDAO;
import com.flightmonitor.dao.SearchHistoryDAO;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.exception.ValidationException;
import com.flightmonitor.model.Flight;
import com.flightmonitor.model.SearchHistory;
import com.flightmonitor.scraper.FlightScraper;
import com.flightmonitor.scraper.ScrapingException;
import com.flightmonitor.util.ValidationUtil;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Orchestrates a flight search: validates input, delegates to a
 * {@link FlightScraper} (injected - real or mock, demonstrating
 * polymorphism), persists results and search history, and provides
 * sorting/filtering helpers consumed by the GUI's TableView.
 */
public class FlightSearchService {

    private final FlightScraper scraper;
    private final FlightDAO flightDAO;
    private final SearchHistoryDAO searchHistoryDAO;

    public FlightSearchService(FlightScraper scraper, FlightDAO flightDAO, SearchHistoryDAO searchHistoryDAO) {
        this.scraper = scraper;
        this.flightDAO = flightDAO;
        this.searchHistoryDAO = searchHistoryDAO;
    }

    public List<Flight> search(int userId, String origin, String destination, LocalDate travelDate)
            throws ValidationException, ScrapingException, DatabaseException {

        ValidationUtil.validateRoute(origin, destination);
        ValidationUtil.validateTravelDate(travelDate);

        List<Flight> flights = scraper.searchFlights(origin.toUpperCase(), destination.toUpperCase(), travelDate);

        for (Flight flight : flights) {
            flightDAO.insert(flight);
        }
        searchHistoryDAO.insert(new SearchHistory(userId, origin.toUpperCase(), destination.toUpperCase(), travelDate));

        return flights;
    }

    public List<Flight> sortByPrice(List<Flight> flights) {
        return flights.stream().sorted(Comparator.comparingDouble(Flight::getPrice)).toList();
    }

    public List<Flight> sortByDuration(List<Flight> flights) {
        return flights.stream().sorted(Comparator.comparingInt(Flight::getDurationMinutes)).toList();
    }

    public List<Flight> sortByDeparture(List<Flight> flights) {
        return flights.stream().sorted(Comparator.comparing(Flight::getDepartureTime)).toList();
    }

    public List<Flight> filterByAirline(List<Flight> flights, String airline) {
        return flights.stream().filter(f -> f.getAirline().equalsIgnoreCase(airline)).toList();
    }

    public List<Flight> filterByMaxPrice(List<Flight> flights, double maxPrice) {
        return flights.stream().filter(f -> f.getPrice() <= maxPrice).toList();
    }

    public List<Flight> filterByMaxStops(List<Flight> flights, int maxStops) {
        return flights.stream().filter(f -> f.getStops() <= maxStops).toList();
    }

    public Flight cheapest(List<Flight> flights) {
        return flights.stream().min(Comparator.comparingDouble(Flight::getPrice)).orElse(null);
    }
}
