package com.flightmonitor.scraper;

import com.flightmonitor.model.Flight;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightScraperTest {

    private static final File FIXTURE = new File("src/test/resources/fixtures/sample_flight_results.html");
    private static final File NO_CONTAINER_FIXTURE = new File("src/test/resources/fixtures/no_results_container.html");

    @Test
    void parsesValidFlightCardsAndSkipsMalformedOnes() throws ScrapingException {
        FlightScraper scraper = new MockFlightScraper(FIXTURE);
        List<Flight> flights = scraper.searchFlights("DAC", "DXB", LocalDate.now().plusDays(30));

        // Fixture has 3 cards; one is intentionally missing its price and must be skipped.
        assertEquals(2, flights.size());
    }

    @Test
    void parsesPriceWithCurrencySymbolAndThousandsComma() throws ScrapingException {
        FlightScraper scraper = new MockFlightScraper(FIXTURE);
        List<Flight> flights = scraper.searchFlights("DAC", "DXB", LocalDate.now().plusDays(30));

        Flight emirates = flights.stream()
                .filter(f -> f.getFlightNumber().equals("EK586"))
                .findFirst()
                .orElseThrow();

        assertEquals(1510.00, emirates.getPrice(), 0.001);
    }

    @Test
    void skipsMalformedCardInsteadOfFailingWholeSearch() throws ScrapingException {
        FlightScraper scraper = new MockFlightScraper(FIXTURE);
        List<Flight> flights = scraper.searchFlights("DAC", "DXB", LocalDate.now().plusDays(30));

        boolean hasFlydubai = flights.stream().anyMatch(f -> f.getFlightNumber().equals("FZ556"));
        assertFalse(hasFlydubai, "A card missing a required field should be skipped, not crash the parser");
    }

    @Test
    void throwsScrapingExceptionWhenResultsContainerIsMissing() {
        FlightScraper scraper = new MockFlightScraper(NO_CONTAINER_FIXTURE);

        assertThrows(ScrapingException.class,
                () -> scraper.searchFlights("DAC", "DXB", LocalDate.now().plusDays(30)));
    }
}
