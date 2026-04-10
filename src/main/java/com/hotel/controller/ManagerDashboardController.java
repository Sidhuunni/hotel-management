package com.hotel.controller;

import java.time.LocalDate;
import java.util.List;

import com.hotel.MainApp;
import com.hotel.model.Bill;
import com.hotel.model.Booking;
import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.service.HotelService;
import com.hotel.util.AlertUtil;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class ManagerDashboardController {

    // ── Stats Labels ──────────────────────────────────────────────────────────
    @FXML private Label totalRoomsLabel;
    @FXML private Label availableRoomsLabel;
    @FXML private Label occupiedRoomsLabel;
    @FXML private Label activeBookingsLabel;
    @FXML private Label totalRevenueLabel;

    // ── Rooms Table ───────────────────────────────────────────────────────────
    @FXML private TableView<Room> roomsTable;
    @FXML private TableColumn<Room, Integer> colRoomId;
    @FXML private TableColumn<Room, String>  colRoomType;
    @FXML private TableColumn<Room, Double>  colRoomPrice;
    @FXML private TableColumn<Room, String>  colRoomStatus;

    // ── Room Form ─────────────────────────────────────────────────────────────
    @FXML private TextField roomIdField;
    @FXML private ComboBox<String> roomTypeCombo;
    @FXML private TextField roomPriceField;
    @FXML private ComboBox<String> roomStatusCombo;
    @FXML private ComboBox<String> roomFilterCombo;

    // ── Bookings Table ────────────────────────────────────────────────────────
    @FXML private TableView<Booking> bookingsTable;
    @FXML private TableColumn<Booking, Integer>    colBkId;
    @FXML private TableColumn<Booking, String>     colBkCustomer;
    @FXML private TableColumn<Booking, Integer>    colBkRoom;
    @FXML private TableColumn<Booking, LocalDate>  colBkCheckIn;
    @FXML private TableColumn<Booking, LocalDate>  colBkCheckOut;
    @FXML private TableColumn<Booking, String>     colBkStatus;

    // ── Customers Table ───────────────────────────────────────────────────────
    @FXML private TableView<Customer> customersTable;
    @FXML private TableColumn<Customer, Integer> colCustId;
    @FXML private TableColumn<Customer, String>  colCustName;
    @FXML private TableColumn<Customer, String>  colCustPhone;
    @FXML private TableColumn<Customer, String>  colCustEmail;

    // ── Bills Table ───────────────────────────────────────────────────────────
    @FXML private TableView<Bill> billsTable;
    @FXML private TableColumn<Bill, Integer> colBillId;
    @FXML private TableColumn<Bill, Integer> colBillBooking;
    @FXML private TableColumn<Bill, String>  colBillCustomer;
    @FXML private TableColumn<Bill, Integer> colBillRoom;
    @FXML private TableColumn<Bill, Long>    colBillDays;
    @FXML private TableColumn<Bill, Double>  colBillTotal;
    @FXML private TableColumn<Bill, String>  colBillDate;
    @FXML private TextArea billReceiptArea;

    // ── Checkout ─────────────────────────────────────────────────────────────
    @FXML private TextField checkoutBookingIdField;

    private final HotelService service = HotelService.getInstance();

    // ── Shared inline style for receipt TextAreas ─────────────────────────────
    private static final String RECEIPT_STYLE =
        "-fx-control-inner-background: #0f172a;" +
        "-fx-background-color: #0f172a;" +
        "-fx-text-fill: #a3e635;" +
        "-fx-font-family: 'Courier New', monospace;" +
        "-fx-font-size: 13px;" +
        "-fx-border-color: #a3e635;" +
        "-fx-border-radius: 6;" +
        "-fx-background-radius: 6;";

    @FXML
    public void initialize() {
        setupRoomsTable();
        setupBookingsTable();
        setupCustomersTable();
        setupBillsTable();
        refreshAll();
    }

    private void setupRoomsTable() {
        colRoomId.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colRoomType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colRoomPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        colRoomStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colRoomStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("Available".equals(s)
                    ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;"
                    : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }
        });

        roomTypeCombo.getItems().addAll("Single", "Double", "Deluxe");
        roomStatusCombo.getItems().addAll("Available", "Occupied");
        roomFilterCombo.getItems().addAll("All", "Single", "Double", "Deluxe");
        roomFilterCombo.setValue("All");

        roomsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, room) -> {
            if (room != null) populateRoomForm(room);
        });
    }

    private void setupBookingsTable() {
        colBkId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colBkCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colBkRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colBkCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colBkCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colBkStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colBkStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("ACTIVE".equals(s)
                    ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;"
                    : "-fx-text-fill: #7f8c8d;");
            }
        });
    }

    private void setupCustomersTable() {
        colCustId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colCustName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCustPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colCustEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    }

    private void setupBillsTable() {
        colBillId.setCellValueFactory(new PropertyValueFactory<>("billId"));
        colBillBooking.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colBillCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colBillRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colBillDays.setCellValueFactory(new PropertyValueFactory<>("durationDays"));
        colBillTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colBillDate.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));

        // ── FIX: apply inline style so JavaFX actually renders green text on dark bg ──
        billReceiptArea.setStyle(RECEIPT_STYLE);

        billsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, bill) -> {
            if (bill != null) billReceiptArea.setText(bill.toReceiptString());
        });
    }

    private void populateRoomForm(Room room) {
        roomIdField.setText(String.valueOf(room.getRoomId()));
        roomTypeCombo.setValue(room.getType());
        roomPriceField.setText(String.valueOf(room.getPricePerDay()));
        roomStatusCombo.setValue(room.getStatus());
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    private void refreshAll() {
        refreshStats();
        refreshRooms();
        refreshBookings();
        refreshCustomers();
        refreshBills();
    }

    private void refreshStats() {
        totalRoomsLabel.setText(String.valueOf(service.getTotalRooms()));
        availableRoomsLabel.setText(String.valueOf(service.getAvailableCount()));
        occupiedRoomsLabel.setText(String.valueOf(service.getOccupiedCount()));
        activeBookingsLabel.setText(String.valueOf(service.getActiveBookingsCount()));
        totalRevenueLabel.setText(String.format("₹%.2f", service.getTotalRevenue()));
    }

    private void refreshRooms() {
        String filter = roomFilterCombo.getValue();
        List<Room> list;
        if (filter == null || "All".equals(filter)) {
            list = service.getAllRooms();
        } else {
            list = service.getAllRooms().stream()
                    .filter(r -> r.getType().equalsIgnoreCase(filter))
                    .toList();
        }
        roomsTable.setItems(FXCollections.observableArrayList(list));
    }

    private void refreshBookings() {
        bookingsTable.setItems(FXCollections.observableArrayList(service.getBookingsSortedByDate()));
    }

    private void refreshCustomers() {
        customersTable.setItems(FXCollections.observableArrayList(service.getAllCustomers()));
    }

    private void refreshBills() {
        billsTable.setItems(FXCollections.observableArrayList(service.getBillsSortedByAmount()));
    }

    // ─── Room Actions ─────────────────────────────────────────────────────────

    @FXML
    private void handleAddRoom() {
        try {
            int id = Integer.parseInt(roomIdField.getText().trim());
            String type = roomTypeCombo.getValue();
            double price = Double.parseDouble(roomPriceField.getText().trim());
            if (type == null) { AlertUtil.showError("Error", "Select room type."); return; }

            Room room = new Room(id, type, price, true);
            if (service.addRoom(room)) {
                AlertUtil.showInfo("Success", "Room #" + id + " added successfully.");
                clearRoomForm();
                refreshAll();
            } else {
                AlertUtil.showError("Error", "Room ID " + id + " already exists.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Error", "Invalid Room ID or Price.");
        }
    }

    @FXML
    private void handleUpdateRoom() {
        try {
            int id = Integer.parseInt(roomIdField.getText().trim());
            String type = roomTypeCombo.getValue();
            double price = Double.parseDouble(roomPriceField.getText().trim());
            String status = roomStatusCombo.getValue();
            if (type == null || status == null) { AlertUtil.showError("Error", "Fill all fields."); return; }

            Room room = new Room(id, type, price, "Available".equals(status));
            if (service.updateRoom(room)) {
                AlertUtil.showInfo("Success", "Room #" + id + " updated.");
                clearRoomForm();
                refreshAll();
            } else {
                AlertUtil.showError("Error", "Room #" + id + " not found.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Input Error", "Invalid Room ID or Price.");
        }
    }

    @FXML
    private void handleDeleteRoom() {
        Room selected = roomsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.showError("Error", "Select a room to delete."); return; }
        if (!AlertUtil.showConfirm("Confirm Delete", "Delete Room #" + selected.getRoomId() + "?")) return;

        if (service.deleteRoom(selected.getRoomId())) {
            AlertUtil.showInfo("Success", "Room deleted.");
            clearRoomForm();
            refreshAll();
        } else {
            AlertUtil.showError("Cannot Delete", "Room has active bookings.");
        }
    }

    @FXML
    private void handleRoomFilter() {
        refreshRooms();
    }

    private void clearRoomForm() {
        roomIdField.clear();
        roomTypeCombo.setValue(null);
        roomPriceField.clear();
        roomStatusCombo.setValue(null);
    }

    // ─── Checkout ─────────────────────────────────────────────────────────────

    @FXML
    private void handleCheckOut() {
        String txt = checkoutBookingIdField.getText().trim();
        if (txt.isEmpty()) { AlertUtil.showError("Error", "Enter a Booking ID."); return; }
        try {
            int bookingId = Integer.parseInt(txt);
            if (!AlertUtil.showConfirm("Confirm Checkout", "Check out booking #" + bookingId + "?")) return;

            Bill bill = service.checkOut(bookingId);
            if (bill != null) {
                billReceiptArea.setText(bill.toReceiptString());
                AlertUtil.showInfo("Checked Out", "Checkout successful!\nTotal: ₹" + bill.getTotalAmount());
                checkoutBookingIdField.clear();
                refreshAll();
            } else {
                AlertUtil.showError("Error", "Booking #" + bookingId + " not found or already checked out.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Error", "Booking ID must be a number.");
        }
    }

    @FXML
    private void handleLogout() {
        MainApp.showLoginScreen();
    }

    @FXML
    private void handleRefresh() {
        refreshAll();
    }
}