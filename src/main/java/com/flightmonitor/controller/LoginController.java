package com.flightmonitor.controller;

import com.flightmonitor.Main;
import com.flightmonitor.exception.AuthenticationException;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void onLogin() {
        errorLabel.setText("");
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            User user = AppContext.authService().login(username, password);
            AppContext.setCurrentUser(user);
            Main.showMainLayout();
        } catch (AuthenticationException e) {
            errorLabel.setText(e.getMessage());
        } catch (DatabaseException e) {
            errorLabel.setText("A database error occurred. Please try again.");
        }
    }

    @FXML
    private void onGoToRegister() {
        Main.showRegister();
    }
}
