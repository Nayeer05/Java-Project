package com.flightmonitor.controller;

import com.flightmonitor.model.FareRecord;
import com.flightmonitor.model.Flight;
import com.flightmonitor.model.MonitoredFlight;
import com.flightmonitor.model.PriceAlert;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MonitoringController {

    @FXML private ListView<String> monitoredList;
    @FXML private Label statusLabel;

    private List<MonitoredFlight> monitored;

    @FXML
    public void initialize() {
        refreshList();
    }

    private void refreshList() {
        monitoredList.getItems().clear();
        try {
            monitored = AppContext.monitoringDAO().findByUser(AppContext.currentUser().getId());
            for (MonitoredFlight mf : monitored) {
                Optional<Flight> flight = AppContext.flightDAO().findById(mf.getFlightId());
                flight.ifPresent(f -> monitoredList.getItems().add(
                        "#" + mf.getId() + "  " + f.getAirline() + " " + f.getFlightNumber() +
                        "  " + f.getOrigin() + "->" + f.getDestination() +
                        "  $" + String.format("%.2f", f.getPrice())));
            }
        } catch (Exception e) {
            statusLabel.setText("Failed to load monitored flights");
        }
    }

    @FXML
    private void onRefreshSelectedPrice() {
        int index = monitoredList.getSelectionModel().getSelectedIndex();
        if (index < 0 || monitored == null || index >= monitored.size()) {
            statusLabel.setText("Select a monitored flight first");
            return;
        }
        MonitoredFlight selected = monitored.get(index);

        // Re-scrapes the route, records the new price, then checks every active
        // alert on this flight against it. This is the piece that was previously
        // missing entirely: refreshPrice() alone never checked alerts at all.
        Task<List<String>> task = new Task<>() {
            @Override
            protected List<String> call() throws Exception {
                double previousPrice = AppContext.fareHistoryDAO().findLatestPrice(selected.getId());
                Optional<FareRecord> newRecordOpt = AppContext.monitoringService().refreshPrice(selected);

                List<String> triggeredMessages = new ArrayList<>();
                if (newRecordOpt.isPresent()) {
                    FareRecord newRecord = newRecordOpt.get();
                    List<PriceAlert> alerts = AppContext.priceAlertDAO().findByMonitoredFlight(selected.getId());
                    for (PriceAlert alert : alerts) {
                        String message = AppContext.alertService().checkAlert(alert, newRecord, previousPrice);
                        if (message != null) {
                            triggeredMessages.add(message);
                            // Deactivate so the same drop doesn't re-notify on every future refresh.
                            AppContext.priceAlertDAO().deactivate(alert.getId());
                        }
                    }
                }
                return triggeredMessages;
            }
        };

        task.setOnSucceeded(e -> {
            statusLabel.setText("Price refreshed");
            refreshList();
            for (String message : task.getValue()) {
                Alert popup = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
                popup.setHeaderText("Price Alert Triggered!");
                popup.showAndWait();
            }
        });
        task.setOnFailed(e -> statusLabel.setText("Failed to refresh price: " + task.getException().getMessage()));

        AppContext.executor().submit(task);
    }

    @FXML
    private void onRemoveSelected() {
        int index = monitoredList.getSelectionModel().getSelectedIndex();
        if (index < 0 || monitored == null || index >= monitored.size()) {
            statusLabel.setText("Select a monitored flight first");
            return;
        }
        MonitoredFlight selected = monitored.get(index);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Stop monitoring this flight? Its price history and any alerts on it will also be deleted.",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    AppContext.monitoringDAO().delete(selected.getId(), AppContext.currentUser().getId());
                    statusLabel.setText("Removed from monitoring");
                    refreshList();
                } catch (Exception e) {
                    statusLabel.setText("Failed to remove: " + e.getMessage());
                }
            }
        });
    }
}
