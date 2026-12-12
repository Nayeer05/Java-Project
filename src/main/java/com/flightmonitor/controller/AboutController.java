package com.flightmonitor.controller;

import com.flightmonitor.Main;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class AboutController {

    @FXML private Label statusLabel;

    @FXML
    private void onDeleteAccount() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete your account permanently? This removes all your monitored flights, " +
                "fare history, price alerts, and search history. This cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    int userId = AppContext.currentUser().getId();
                    AppContext.authService().deleteAccount(userId);
                    AppContext.setCurrentUser(null);
                    Main.showLogin();
                } catch (Exception e) {
                    statusLabel.setText("Failed to delete account: " + e.getMessage());
                }
            }
        });
    }
}
