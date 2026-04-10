package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main JavaFX Application entry point.
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("🏨 Grand Hotel Management System");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        showLoginScreen();
        primaryStage.show();
    }

    public static void showLoginScreen() {
        loadScene("/com/hotel/fxml/login.fxml", 600, 450);
    }

    public static void showManagerDashboard() {
        loadScene("/com/hotel/fxml/manager_dashboard.fxml", 1100, 700);
    }

    public static void showCustomerDashboard(int customerId) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/hotel/fxml/customer_dashboard.fxml"));
            Parent root = loader.load();
            com.hotel.controller.CustomerDashboardController ctrl = loader.getController();
            ctrl.setCustomerId(customerId);
            Scene scene = new Scene(root, 1100, 700);
            scene.getStylesheets().add(MainApp.class.getResource("/com/hotel/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void loadScene(String fxmlPath, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            String css = MainApp.class.getResource("/com/hotel/css/style.css").toExternalForm();
            scene.getStylesheets().add(css);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
