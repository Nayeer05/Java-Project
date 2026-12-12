package com.flightmonitor.scraper;

import com.flightmonitor.config.AppConfig;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * The real scraper implementation: issues a genuine HTTP GET request via
 * Jsoup and parses the returned HTML - no hardcoded flight data anywhere in
 * this class.
 *
 * Target source: this project's own {@code FakeOtaServer} (see the
 * {@code testsite} package), configured via {@code scraper.baseUrl} in
 * config.properties. Real third-party OTA/airline sites render fares with
 * JavaScript and actively block automated scraping (robots.txt, CAPTCHA,
 * bot-detection) - see the project report's "Web Scraping Methodology"
 * section for the full justification. Swapping to a different HTML source
 * later only requires changing scraper.baseUrl and, if the HTML shape
 * differs, the selector constants in {@link AbstractFlightScraper}.
 */
public class JsoupFlightScraper extends AbstractFlightScraper {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    protected Document fetchDocument(String origin, String destination, LocalDate date) throws ScrapingException {
        String baseUrl = AppConfig.get("scraper.baseUrl");
        int timeout = AppConfig.getInt("scraper.timeout");

        String url = baseUrl + "?from=" + origin + "&to=" + destination + "&date=" + date.format(DATE_FORMAT);

        try {
            return Jsoup.connect(url)
                    .timeout(timeout)
                    .userAgent("FlightFareMonitor-CourseProject/1.0")
                    .get();
        } catch (SocketTimeoutException e) {
            throw new ScrapingException("Request to " + url + " timed out after " + timeout + "ms", e);
        } catch (IOException e) {
            throw new ScrapingException("Failed to connect to or parse " + url, e);
        }
    }

    @Override
    protected String sourceName() {
        return "fake-ota-jsoup";
    }
}
