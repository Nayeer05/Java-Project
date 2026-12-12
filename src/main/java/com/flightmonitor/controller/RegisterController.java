package com.flightmonitor.controller;

import com.flightmonitor.Main;
import com.flightmonitor.exception.ApplicationException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;

    @FXML
    private void onRegister() {
        errorLabel.setText("");
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match");
            return;
        }

        try {
            AppContext.authService().register(username, password);
            Main.showLogin();
        } catch (ApplicationException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onBackToLogin() {
        Main.showLogin();
    }
}
