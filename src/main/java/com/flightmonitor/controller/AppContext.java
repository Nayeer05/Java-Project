package com.flightmonitor.controller;

import com.flightmonitor.dao.FareHistoryDAO;
import com.flightmonitor.dao.FlightDAO;
import com.flightmonitor.dao.MonitoringDAO;
import com.flightmonitor.dao.PriceAlertDAO;
import com.flightmonitor.dao.SearchHistoryDAO;
import com.flightmonitor.dao.UserDAO;
import com.flightmonitor.model.User;
import com.flightmonitor.scraper.FlightScraper;
import com.flightmonitor.scraper.JsoupFlightScraper;
import com.flightmonitor.service.AlertService;
import com.flightmonitor.service.AuthenticationService;
import com.flightmonitor.service.FareMonitoringService;
import com.flightmonitor.service.FlightSearchService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Deviation from the original architecture, documented here as requested:
 * JavaFX's FXMLLoader instantiates controllers itself (no constructor
 * injection), so DAOs and services can't be passed into each controller's
 * constructor the way they are in {@code FlightSearchServiceTest} etc.
 * AppContext is a small, single-purpose holder of shared singleton
 * instances and the current session's logged-in user, so controllers stay
 * thin and simply call {@code AppContext.searchService()} etc.
 */
public final class AppContext {

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "flightmonitor-worker");
        t.setDaemon(true);
        return t;
    });

    private static final UserDAO USER_DAO = new UserDAO();
    private static final FlightDAO FLIGHT_DAO = new FlightDAO();
    private static final FareHistoryDAO FARE_HISTORY_DAO = new FareHistoryDAO();
    private static final MonitoringDAO MONITORING_DAO = new MonitoringDAO();
    private static final PriceAlertDAO PRICE_ALERT_DAO = new PriceAlertDAO();
    private static final SearchHistoryDAO SEARCH_HISTORY_DAO = new SearchHistoryDAO();

    private static final FlightScraper SCRAPER = new JsoupFlightScraper();

    private static final AuthenticationService AUTH_SERVICE = new AuthenticationService(USER_DAO);
    private static final FlightSearchService SEARCH_SERVICE =
            new FlightSearchService(SCRAPER, FLIGHT_DAO, SEARCH_HISTORY_DAO);
    private static final FareMonitoringService MONITORING_SERVICE =
            new FareMonitoringService(MONITORING_DAO, FARE_HISTORY_DAO, FLIGHT_DAO, SCRAPER);
    private static final AlertService ALERT_SERVICE = new AlertService(PRICE_ALERT_DAO);

    private static User currentUser;

    private AppContext() {
        // static holder - no instances
    }

    public static ExecutorService executor() { return EXECUTOR; }

    public static AuthenticationService authService() { return AUTH_SERVICE; }
    public static FlightSearchService searchService() { return SEARCH_SERVICE; }
    public static FareMonitoringService monitoringService() { return MONITORING_SERVICE; }
    public static AlertService alertService() { return ALERT_SERVICE; }

    public static FlightDAO flightDAO() { return FLIGHT_DAO; }
    public static FareHistoryDAO fareHistoryDAO() { return FARE_HISTORY_DAO; }
    public static MonitoringDAO monitoringDAO() { return MONITORING_DAO; }
    public static PriceAlertDAO priceAlertDAO() { return PRICE_ALERT_DAO; }
    public static SearchHistoryDAO searchHistoryDAO() { return SEARCH_HISTORY_DAO; }

    public static User currentUser() { return currentUser; }
    public static void setCurrentUser(User user) { currentUser = user; }
}
