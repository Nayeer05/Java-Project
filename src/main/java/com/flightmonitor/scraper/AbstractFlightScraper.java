package com.flightmonitor.scraper;

import com.flightmonitor.model.Flight;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Shared logic for every scraper implementation: HTML structure knowledge
 * (CSS selectors), price parsing, and per-card error resilience. Subclasses
 * only need to say HOW to obtain the raw {@link Document} - via a real HTTP
 * request or a local file - everything after that is identical, which is the
 * point of putting it here instead of duplicating it.
 *
 * All CSS selectors are declared in ONE place (this class) as requested,
 * so a change to the target page's HTML only requires editing these
 * constants, not hunting through the rest of the codebase.
 */
public abstract class AbstractFlightScraper implements FlightScraper {

    protected static final String RESULTS_CONTAINER_SELECTOR = ".flight-results";
    protected static final String FLIGHT_CARD_SELECTOR = ".flight-card";
    protected static final String AIRLINE_SELECTOR = ".airline-name";
    protected static final String FLIGHT_NUMBER_SELECTOR = ".flight-number";
    protected static final String ORIGIN_SELECTOR = ".origin";
    protected static final String DESTINATION_SELECTOR = ".destination";
    protected static final String DEPARTURE_SELECTOR = ".departure-time";
    protected static final String ARRIVAL_SELECTOR = ".arrival-time";
    protected static final String DURATION_SELECTOR = ".duration-minutes";
    protected static final String STOPS_SELECTOR = ".stops";
    protected static final String PRICE_SELECTOR = ".price";
    protected static final String CURRENCY_ATTRIBUTE = "data-currency";

    private static final Pattern PRICE_PATTERN = Pattern.compile("[0-9]+(\\.[0-9]+)?");

    /** Subclasses supply the raw HTML document; only they know whether it comes from HTTP or disk. */
    protected abstract Document fetchDocument(String origin, String destination, LocalDate date)
            throws ScrapingException;

    /** Recorded on every Flight this scraper produces, e.g. "fake-ota-jsoup" or "mock-fixture". */
    protected abstract String sourceName();

    @Override
    public final List<Flight> searchFlights(String origin, String destination, LocalDate date)
            throws ScrapingException {
        Document doc = fetchDocument(origin, destination, date);
        return parseFlights(doc);
    }

    /**
     * Extracts Flight objects from the parsed document. An empty results
     * container is a legitimate "no flights on this route" outcome. A MISSING
     * results container, however, almost always means the page's HTML
     * structure changed and our selectors are stale - that's the case we
     * escalate as a ScrapingException rather than silently returning nothing.
     */
    protected List<Flight> parseFlights(Document doc) throws ScrapingException {
        if (doc.select(RESULTS_CONTAINER_SELECTOR).isEmpty()) {
            throw new ScrapingException(
                    "Expected container '" + RESULTS_CONTAINER_SELECTOR + "' not found - " +
                    "the source page's HTML structure may have changed");
        }

        Elements cards = doc.select(FLIGHT_CARD_SELECTOR);
        List<Flight> flights = new ArrayList<>();
        for (Element card : cards) {
            try {
                flights.add(parseCard(card));
            } catch (RuntimeException e) {
                // A single malformed listing shouldn't fail the whole search -
                // skip it and keep going. This is logged, not swallowed silently.
                System.err.println("Skipping unparsable flight card (" + e.getMessage() + ")");
            }
        }
        return flights;
    }

    private Flight parseCard(Element card) {
        String airline = requireText(card, AIRLINE_SELECTOR);
        String flightNumber = requireText(card, FLIGHT_NUMBER_SELECTOR);
        String origin = requireText(card, ORIGIN_SELECTOR);
        String destination = requireText(card, DESTINATION_SELECTOR);
        LocalDateTime departure = LocalDateTime.parse(requireText(card, DEPARTURE_SELECTOR));
        LocalDateTime arrival = LocalDateTime.parse(requireText(card, ARRIVAL_SELECTOR));
        int duration = Integer.parseInt(requireText(card, DURATION_SELECTOR));
        int stops = Integer.parseInt(requireText(card, STOPS_SELECTOR));
        double price = parsePrice(requireText(card, PRICE_SELECTOR));

        Element priceEl = card.selectFirst(PRICE_SELECTOR);
        String currency = priceEl.attr(CURRENCY_ATTRIBUTE);
        if (currency.isBlank()) {
            currency = "USD";
        }

        return new Flight(airline, flightNumber, origin, destination,
                departure, arrival, duration, stops, price, currency, sourceName());
    }

    private String requireText(Element card, String selector) {
        Element el = card.selectFirst(selector);
        if (el == null) {
            throw new IllegalStateException("Missing element for selector: " + selector);
        }
        String text = el.text().trim();
        if (text.isEmpty()) {
            throw new IllegalStateException("Empty text for selector: " + selector);
        }
        return text;
    }

    /** Strips currency symbols/commas and parses the numeric price, e.g. "$1,234.50" -> 1234.50 */
    private double parsePrice(String rawPrice) {
        Matcher matcher = PRICE_PATTERN.matcher(rawPrice.replace(",", ""));
        if (!matcher.find()) {
            throw new IllegalStateException("Could not parse a numeric price from: " + rawPrice);
        }
        return Double.parseDouble(matcher.group());
    }
}
