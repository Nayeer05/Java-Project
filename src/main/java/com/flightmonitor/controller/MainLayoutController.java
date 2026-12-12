package com.flightmonitor.controller;

import com.flightmonitor.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/** The post-login shell: sidebar navigation + a content area that swaps between sub-views. */
public class MainLayoutController {

    @FXML private StackPane contentArea;

    @FXML
    public void initialize() {
        showDashboard();
    }

    @FXML private void showDashboard() { load("/fxml/dashboard.fxml"); }
    @FXML private void showSearch() { load("/fxml/search.fxml"); }
    @FXML private void showMonitoring() { load("/fxml/monitoring.fxml"); }
    @FXML private void showHistory() { load("/fxml/history.fxml"); }
    @FXML private void showAlerts() { load("/fxml/alerts.fxml"); }
    @FXML private void showAbout() { load("/fxml/about.fxml"); }

    @FXML
    private void onLogout() {
        AppContext.setCurrentUser(null);
        Main.showLogin();
    }

    private void load(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + fxmlPath, e);
        }
    }
}
