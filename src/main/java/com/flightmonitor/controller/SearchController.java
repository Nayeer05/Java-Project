package com.flightmonitor.controller;

import com.flightmonitor.exception.ApplicationException;
import com.flightmonitor.model.Flight;
import com.flightmonitor.util.DateUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class SearchController {

    @FXML private TextField originField;
    @FXML private TextField destinationField;
    @FXML private DatePicker travelDatePicker;
    @FXML private Label statusLabel;

    @FXML private TableView<Flight> resultsTable;
    @FXML private TableColumn<Flight, String> airlineColumn;
    @FXML private TableColumn<Flight, String> flightNumberColumn;
    @FXML private TableColumn<Flight, String> departureColumn;
    @FXML private TableColumn<Flight, String> arrivalColumn;
    @FXML private TableColumn<Flight, String> durationColumn;
    @FXML private TableColumn<Flight, Integer> stopsColumn;
    @FXML private TableColumn<Flight, Double> priceColumn;

    @FXML private TextField airlineFilterField;
    @FXML private TextField maxPriceFilterField;

    private List<Flight> lastResults;

    @FXML
    public void initialize() {
        airlineColumn.setCellValueFactory(new PropertyValueFactory<>("airline"));
        flightNumberColumn.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
        stopsColumn.setCellValueFactory(new PropertyValueFactory<>("stops"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        departureColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DateUtil.formatDateTime(cell.getValue().getDepartureTime())));
        arrivalColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DateUtil.formatDateTime(cell.getValue().getArrivalTime())));
        durationColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(DateUtil.formatDuration(cell.getValue().getDurationMinutes())));
    }

    /**
     * Runs the scrape on a background thread via javafx.concurrent.Task so the
     * GUI never freezes while Jsoup makes its HTTP request. Results are pushed
     * back onto the JavaFX Application Thread automatically by onSucceeded.
     */
    @FXML
    private void onSearch() {
        statusLabel.setText("Searching...");
        resultsTable.getItems().clear();

        String origin = originField.getText();
        String destination = destinationField.getText();
        LocalDate date = travelDatePicker.getValue();
        int userId = AppContext.currentUser().getId();

        Task<List<Flight>> searchTask = new Task<>() {
            @Override
            protected List<Flight> call() throws Exception {
                return AppContext.searchService().search(userId, origin, destination, date);
            }
        };

        searchTask.setOnSucceeded(e -> {
            lastResults = searchTask.getValue();
            resultsTable.getItems().setAll(lastResults);
            highlightCheapest();
            statusLabel.setText(lastResults.size() + " flights found");
        });

        searchTask.setOnFailed(e -> {
            Throwable ex = searchTask.getException();
            String message = (ex instanceof ApplicationException) ? ex.getMessage() : "Search failed. Please try again.";
            statusLabel.setText(message);
        });

        AppContext.executor().submit(searchTask);
    }

    private void highlightCheapest() {
        if (lastResults == null || lastResults.isEmpty()) {
            return;
        }
        Flight cheapest = AppContext.searchService().cheapest(lastResults);
        resultsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Flight flight, boolean empty) {
                super.updateItem(flight, empty);
                setStyle((!empty && flight == cheapest) ? "-fx-background-color: #d4f7dc;" : "");
            }
        });
    }

    @FXML
    private void onSortByPrice() {
        if (lastResults != null) resultsTable.getItems().setAll(AppContext.searchService().sortByPrice(lastResults));
    }

    @FXML
    private void onSortByDuration() {
        if (lastResults != null) resultsTable.getItems().setAll(AppContext.searchService().sortByDuration(lastResults));
    }

    @FXML
    private void onSortByDeparture() {
        if (lastResults != null) resultsTable.getItems().setAll(AppContext.searchService().sortByDeparture(lastResults));
    }

    @FXML
    private void onApplyFilters() {
        if (lastResults == null) {
            return;
        }
        List<Flight> filtered = lastResults;

        String airline = airlineFilterField.getText();
        if (airline != null && !airline.isBlank()) {
            filtered = AppContext.searchService().filterByAirline(filtered, airline);
        }
        String maxPriceText = maxPriceFilterField.getText();
        if (maxPriceText != null && !maxPriceText.isBlank()) {
            try {
                double maxPrice = Double.parseDouble(maxPriceText);
                filtered = AppContext.searchService().filterByMaxPrice(filtered, maxPrice);
            } catch (NumberFormatException ignored) {
                // Leave results unfiltered by price if the field isn't a valid number.
            }
        }
        resultsTable.getItems().setAll(filtered);
    }

    @FXML
    private void onMonitorSelected() {
        Flight selected = resultsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a flight first");
            return;
        }
        try {
            AppContext.monitoringService().monitorFlight(AppContext.currentUser().getId(), selected);
            statusLabel.setText("Now monitoring " + selected.getFlightNumber());
        } catch (Exception e) {
            statusLabel.setText("Could not monitor flight: " + e.getMessage());
        }
    }
}
