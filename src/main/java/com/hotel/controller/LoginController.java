package com.hotel.controller;

import com.hotel.MainApp;
import com.hotel.model.Customer;
import com.hotel.service.HotelService;
import com.hotel.util.AlertUtil;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField customerNameField;
    @FXML private TextField customerPhoneField;
    @FXML private TextField customerEmailField;
    @FXML private TextField customerIdField;
    @FXML private TabPane loginTabPane;

    @FXML
    public void initialize() {
        // initialization handled by FXML defaults
    }

    @FXML
    private void handleManagerLogin() {
        String user = usernameField.getText().trim();
        String pass = passwordField.getText().trim();

        if (user.equals("admin") && pass.equals("admin123")) {
            MainApp.showManagerDashboard();
        } else {
            AlertUtil.showError("Login Failed", "Invalid credentials.\nUsername: admin | Password: admin123");
        }
    }

    @FXML
    private void handleCustomerLogin() {
        String idText = customerIdField.getText().trim();
        if (idText.isEmpty()) {
            AlertUtil.showError("Input Error", "Please enter your Customer ID.");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            Customer c = HotelService.getInstance().getCustomerById(id);
            if (c != null) {
                MainApp.showCustomerDashboard(id);
            } else {
                AlertUtil.showError("Not Found", "No customer found with ID: " + id
                        + "\nPlease register first.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Error", "Customer ID must be a number.");
        }
    }

    @FXML
    private void handleCustomerRegister() {
        String name  = customerNameField.getText().trim();
        String phone = customerPhoneField.getText().trim();
        String email = customerEmailField.getText().trim();

        // ── Name must not be empty ────────────────────────────────────────────
        if (name.isEmpty()) {
            AlertUtil.showError("Input Error", "Name cannot be empty.");
            return;
        }

        // ── Name must only contain letters and spaces ─────────────────────────
        if (!name.matches("[a-zA-Z ]+")) {
            AlertUtil.showError("Input Error", "Name must contain only letters.\nNumbers and special characters are not allowed.");
            return;
        }

        // ── Phone must not be empty ───────────────────────────────────────────
        if (phone.isEmpty()) {
            AlertUtil.showError("Input Error", "Phone number cannot be empty.");
            return;
        }

        // ── Phone must be exactly 10 digits ───────────────────────────────────
        if (!phone.matches("\\d{10}")) {
            AlertUtil.showError("Input Error", "Phone must be exactly 10 digits.\nNo letters or special characters allowed.");
            return;
        }

        // ── Email format check (optional field) ───────────────────────────────
        if (!email.isEmpty() && !email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            AlertUtil.showError("Input Error", "Please enter a valid email address.\nExample: user@example.com");
            return;
        }

        Customer c = HotelService.getInstance().addCustomer(name, phone, email, "");
        AlertUtil.showInfo("Registered!", "Welcome, " + name + "!\nYour Customer ID is: " + c.getCustomerId()
                + "\n\nPlease save this ID for future logins.");

        customerNameField.clear();
        customerPhoneField.clear();
        customerEmailField.clear();
        customerIdField.setText(String.valueOf(c.getCustomerId()));
    }
}