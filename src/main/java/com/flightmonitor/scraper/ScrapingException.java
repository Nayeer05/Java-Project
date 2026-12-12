package com.flightmonitor.scraper;

import com.flightmonitor.exception.ApplicationException;

/**
 * Thrown when the scraping layer cannot produce results: connection failure,
 * timeout, unexpected HTML structure, or no elements matching the configured
 * selectors. Carries enough detail to log the technical cause while the GUI
 * shows a friendly message.
 */
public class ScrapingException extends ApplicationException {

    public ScrapingException(String message) {
        super(message);
    }

    public ScrapingException(String message, Throwable cause) {
        super(message, cause);
    }
}
