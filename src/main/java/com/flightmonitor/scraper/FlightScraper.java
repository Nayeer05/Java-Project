package com.flightmonitor.scraper;

import com.flightmonitor.model.Flight;

import java.time.LocalDate;
import java.util.List;

/**
 * Contract for anything that can produce a list of {@link Flight} offers for
 * a given route and date. Implementations decide HOW the data is obtained
 * (real HTTP + Jsoup parsing, or a local HTML fixture for tests) - callers
 * only depend on this interface, which is what lets {@code FlightSearchService}
 * swap scrapers without any code change (polymorphism in practice).
 */
public interface FlightScraper {

    List<Flight> searchFlights(String origin, String destination, LocalDate date) throws ScrapingException;
}
