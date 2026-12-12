package com.flightmonitor.controller;

import com.flightmonitor.model.FareRecord;
import com.flightmonitor.model.Flight;
import com.flightmonitor.model.MonitoredFlight;
import com.flightmonitor.service.FareMonitoringService;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.util.List;
import java.util.Optional;

public class HistoryController {

    @FXML private ComboBox<String> flightSelector;
    @FXML private Label currentLabel;
    @FXML private Label lowestLabel;
    @FXML private Label highestLabel;
    @FXML private Label averageLabel;
    @FXML private Label changeLabel;
    @FXML private LineChart<String, Number> priceChart;

    private List<MonitoredFlight> monitored;

    @FXML
    public void initialize() {
        try {
            monitored = AppContext.monitoringDAO().findByUser(AppContext.currentUser().getId());
            for (MonitoredFlight mf : monitored) {
                Optional<Flight> flight = AppContext.flightDAO().findById(mf.getFlightId());
                flight.ifPresent(f -> flightSelector.getItems().add(
                        "#" + mf.getId() + " " + f.getOrigin() + "->" + f.getDestination()));
            }
        } catch (Exception ignored) {
            // Empty selector is an acceptable state for a user with no monitored flights yet.
        }
    }

    @FXML
    private void onFlightSelected() {
        int index = flightSelector.getSelectionModel().getSelectedIndex();
        if (index < 0 || monitored == null) {
            return;
        }
        MonitoredFlight selected = monitored.get(index);

        try {
            List<FareRecord> history = AppContext.fareHistoryDAO().findByMonitoredFlight(selected.getId());
            FareMonitoringService.PriceSummary summary = AppContext.monitoringService().summarize(history);

            currentLabel.setText(String.format("$%.2f", summary.current()));
            lowestLabel.setText(String.format("$%.2f", summary.lowest()));
            highestLabel.setText(String.format("$%.2f", summary.highest()));
            averageLabel.setText(String.format("$%.2f", summary.average()));
            changeLabel.setText(String.format("$%.2f (%.1f%%)", summary.change(), summary.percentChange()));

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Price");
            for (FareRecord record : history) {
                series.getData().add(new XYChart.Data<>(record.getRecordedAt().toLocalDate().toString(), record.getPrice()));
            }
            priceChart.getData().setAll(series);
        } catch (Exception e) {
            currentLabel.setText("Error loading history");
        }
    }
}
