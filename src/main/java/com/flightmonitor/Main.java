package com.flightmonitor;

import com.flightmonitor.config.AppConfig;
import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.testsite.FakeOtaServer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Application entry point. On startup this:
 * 1) initializes the SQLite schema (safe to run every time - idempotent),
 * 2) starts the local FakeOtaServer, which is the real target the Jsoup
 *    scraper hits over HTTP,
 * 3) shows the Login screen.
 */
public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        DatabaseManager.initializeSchema();
        startFakeOtaServer();

        showLogin();

        stage.setTitle("Flight Ticket Fare Monitor");
        stage.show();
    }

    private void startFakeOtaServer() {
        try {
            int port = AppConfig.getInt("testsite.port");
            new FakeOtaServer(port).start();
        } catch (IOException e) {
            // Most likely the port is already bound by a previous run - not fatal,
            // the scraper will simply hit the already-running instance.
            System.err.println("FakeOtaServer did not start (it may already be running): " + e.getMessage());
        }
    }

    public static void showLogin() {
        loadScene("/fxml/login.fxml", 480, 380);
    }

    public static void showRegister() {
        loadScene("/fxml/register.fxml", 480, 420);
    }

    public static void showMainLayout() {
        loadScene("/fxml/main_layout.fxml", 1100, 700);
    }

    private static void loadScene(String fxmlPath, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(Main.class.getResource("/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + fxmlPath, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
