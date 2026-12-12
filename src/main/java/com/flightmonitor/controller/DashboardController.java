package com.flightmonitor.controller;

import com.flightmonitor.model.Flight;
import com.flightmonitor.model.MonitoredFlight;
import com.flightmonitor.model.SearchHistory;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;
import java.util.Optional;

public class DashboardController {

    @FXML private Label monitoredCountLabel;
    @FXML private Label activeAlertsLabel;
    @FXML private Label bestPriceLabel;
    @FXML private ListView<String> recentSearchesList;
    @FXML private ListView<String> recentFlightsList;

    @FXML
    public void initialize() {
        int userId = AppContext.currentUser().getId();
        try {
            List<MonitoredFlight> monitored = AppContext.monitoringDAO().findByUser(userId);
            monitoredCountLabel.setText(String.valueOf(monitored.size()));

            int activeAlerts = AppContext.priceAlertDAO().countActiveByUser(userId);
            activeAlertsLabel.setText(String.valueOf(activeAlerts));

            double best = Double.MAX_VALUE;
            for (MonitoredFlight mf : monitored) {
                Optional<Flight> flight = AppContext.flightDAO().findById(mf.getFlightId());
                if (flight.isPresent()) {
                    best = Math.min(best, flight.get().getPrice());
                    recentFlightsList.getItems().add(
                            flight.get().getOrigin() + " -> " + flight.get().getDestination() +
                            "    $" + String.format("%.2f", flight.get().getPrice()));
                }
            }
            bestPriceLabel.setText(monitored.isEmpty() ? "-" : String.format("$%.2f", best));

            List<SearchHistory> recentSearches = AppContext.searchHistoryDAO().findRecentByUser(userId, 5);
            for (SearchHistory sh : recentSearches) {
                recentSearchesList.getItems().add(
                        sh.getOrigin() + " -> " + sh.getDestination() + " on " + sh.getTravelDate());
            }
        } catch (Exception e) {
            monitoredCountLabel.setText("-");
            activeAlertsLabel.setText("-");
            bestPriceLabel.setText("-");
        }
    }
}
