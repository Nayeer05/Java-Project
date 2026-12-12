package com.flightmonitor.scraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Test-only scraper: parses a locally saved HTML fixture instead of making a
 * network call, so scraper-parsing logic can be unit tested reliably and
 * offline (see {@code src/test/resources/fixtures/sample_flight_results.html}).
 * Never wired into the running application - only used from JUnit tests.
 * Demonstrates polymorphism alongside {@link JsoupFlightScraper}: both
 * extend {@link AbstractFlightScraper} and are interchangeable wherever a
 * {@link FlightScraper} is expected.
 */
public class MockFlightScraper extends AbstractFlightScraper {

    private final File fixtureFile;

    public MockFlightScraper(File fixtureFile) {
        this.fixtureFile = fixtureFile;
    }

    @Override
    protected Document fetchDocument(String origin, String destination, LocalDate date) throws ScrapingException {
        try {
            return Jsoup.parse(fixtureFile, "UTF-8");
        } catch (IOException e) {
            throw new ScrapingException("Failed to read fixture file: " + fixtureFile, e);
        }
    }

    @Override
    protected String sourceName() {
        return "mock-fixture";
    }
}
