package com.flightmonitor.controller;

import com.flightmonitor.model.MonitoredFlight;
import com.flightmonitor.model.PriceAlert;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.List;

public class AlertController {

    @FXML private ComboBox<String> flightSelector;
    @FXML private TextField targetPriceField;
    @FXML private Label statusLabel;
    @FXML private ListView<String> alertsList;

    private List<MonitoredFlight> monitored;

    @FXML
    public void initialize() {
        try {
            monitored = AppContext.monitoringDAO().findByUser(AppContext.currentUser().getId());
            for (MonitoredFlight mf : monitored) {
                AppContext.flightDAO().findById(mf.getFlightId()).ifPresent(f ->
                        flightSelector.getItems().add("#" + mf.getId() + " " + f.getOrigin() + "->" + f.getDestination()));
            }
            refreshAlerts();
        } catch (Exception e) {
            statusLabel.setText("Failed to load monitored flights");
        }
    }

    private void refreshAlerts() {
        alertsList.getItems().clear();
        try {
            List<PriceAlert> alerts = AppContext.alertService().getActiveAlerts();
            for (PriceAlert alert : alerts) {
                alertsList.getItems().add("Monitored #" + alert.getMonitoredFlightId() +
                        "  notify when price < $" + String.format("%.2f", alert.getTargetPrice()));
            }
        } catch (Exception ignored) {
            // An empty list is fine if there are no active alerts yet.
        }
    }

    @FXML
    private void onCreateAlert() {
        int index = flightSelector.getSelectionModel().getSelectedIndex();
        if (index < 0 || monitored == null) {
            statusLabel.setText("Select a monitored flight first");
            return;
        }
        try {
            double target = Double.parseDouble(targetPriceField.getText());
            MonitoredFlight selected = monitored.get(index);
            AppContext.alertService().createAlert(selected.getId(), target);
            statusLabel.setText("Alert created");
            refreshAlerts();
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a valid target price");
        } catch (Exception e) {
            statusLabel.setText("Failed to create alert: " + e.getMessage());
        }
    }
}
