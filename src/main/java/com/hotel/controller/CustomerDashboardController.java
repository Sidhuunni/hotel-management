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
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class CustomerDashboardController {

    // ── Customer info ─────────────────────────────────────────────────────────
    @FXML private Label welcomeLabel;
    @FXML private Label customerIdLabel;
    @FXML private Label customerPhoneLabel;

    // ── Available Rooms Table ─────────────────────────────────────────────────
    @FXML private TableView<Room> availableRoomsTable;
    @FXML private TableColumn<Room, Integer> colAvRoomId;
    @FXML private TableColumn<Room, String>  colAvRoomType;
    @FXML private TableColumn<Room, Double>  colAvRoomPrice;
    @FXML private TableColumn<Room, String>  colAvRoomStatus;
    @FXML private ComboBox<String> filterTypeCombo;
    @FXML private TextField maxPriceField;

    // ── Booking Form ──────────────────────────────────────────────────────────
    @FXML private TextField bookRoomIdField;
    @FXML private DatePicker checkInPicker;
    @FXML private DatePicker checkOutPicker;
    @FXML private Label bookingSummaryLabel;

    // ── My Bookings Table ─────────────────────────────────────────────────────
    @FXML private TableView<Booking> myBookingsTable;
    @FXML private TableColumn<Booking, Integer>   colMyBkId;
    @FXML private TableColumn<Booking, Integer>   colMyBkRoom;
    @FXML private TableColumn<Booking, LocalDate> colMyBkCheckIn;
    @FXML private TableColumn<Booking, LocalDate> colMyBkCheckOut;
    @FXML private TableColumn<Booking, String>    colMyBkStatus;
    @FXML private TextField checkoutBkIdField;

    // ── Bill Area ─────────────────────────────────────────────────────────────
    @FXML private TextArea billArea;

    private int customerId;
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

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
        Customer c = service.getCustomerById(customerId);
        if (c != null) {
            welcomeLabel.setText("Welcome, " + c.getName() + "!");
            customerIdLabel.setText("ID: " + c.getCustomerId());
            customerPhoneLabel.setText("Phone: " + c.getPhone());
        }
        refreshAll();
    }

    @FXML
    public void initialize() {
        setupAvailableRoomsTable();
        setupMyBookingsTable();

        filterTypeCombo.getItems().addAll("All", "Single", "Double", "Deluxe");
        filterTypeCombo.setValue("All");

        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(1));

        // ── FIX: apply inline style so JavaFX actually renders green text on dark bg ──
        billArea.setStyle(RECEIPT_STYLE);

        // Auto-fill room id when selecting from table
        availableRoomsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, room) -> {
            if (room != null) {
                bookRoomIdField.setText(String.valueOf(room.getRoomId()));
                updateBookingSummary();
            }
        });
    }

    private void setupAvailableRoomsTable() {
        colAvRoomId.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colAvRoomType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colAvRoomPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        colAvRoomStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void setupMyBookingsTable() {
        colMyBkId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colMyBkRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colMyBkCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colMyBkCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colMyBkStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colMyBkStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("ACTIVE".equals(s)
                    ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;"
                    : "-fx-text-fill: #7f8c8d;");
            }
        });

        myBookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, bk) -> {
            if (bk != null) checkoutBkIdField.setText(String.valueOf(bk.getBookingId()));
        });
    }

    private void refreshAll() {
        refreshAvailableRooms();
        refreshMyBookings();
    }

    private void refreshAvailableRooms() {
        String type = filterTypeCombo.getValue();
        Double maxPrice = null;
        try {
            String p = maxPriceField.getText().trim();
            if (!p.isEmpty()) maxPrice = Double.parseDouble(p);
        } catch (NumberFormatException ignored) {}

        List<Room> rooms = service.searchRooms(
            "All".equals(type) ? null : type,
            maxPrice
        );
        availableRoomsTable.setItems(FXCollections.observableArrayList(rooms));
    }

    private void refreshMyBookings() {
        myBookingsTable.setItems(FXCollections.observableArrayList(
            service.getBookingsByCustomer(customerId)
        ));
    }

    private void updateBookingSummary() {
        try {
            String idTxt = bookRoomIdField.getText().trim();
            if (idTxt.isEmpty()) return;
            int roomId = Integer.parseInt(idTxt);
            Room room = service.getRoomById(roomId);
            LocalDate in = checkInPicker.getValue();
            LocalDate out = checkOutPicker.getValue();

            if (room != null && in != null && out != null && out.isAfter(in)) {
                long days = in.until(out, java.time.temporal.ChronoUnit.DAYS);
                double total = days * room.getPricePerDay();
                bookingSummaryLabel.setText(String.format(
                    "Room #%d | %s | ₹%.2f/day × %d day(s) = ₹%.2f",
                    room.getRoomId(), room.getType(), room.getPricePerDay(), days, total
                ));
            }
        } catch (Exception ignored) {}
    }

    @FXML
    private void handleSearchRooms() {
        refreshAvailableRooms();
    }

    @FXML
    private void handleDateChanged() {
        updateBookingSummary();
    }

    @FXML
    private void handleBookRoom() {
        String idTxt = bookRoomIdField.getText().trim();
        if (idTxt.isEmpty()) { AlertUtil.showError("Error", "Select a room first."); return; }

        LocalDate in  = checkInPicker.getValue();
        LocalDate out = checkOutPicker.getValue();

        if (in == null || out == null) {
            AlertUtil.showError("Error", "Select check-in and check-out dates.");
            return;
        }
        if (!out.isAfter(in)) {
            AlertUtil.showError("Error", "Check-out must be after check-in.");
            return;
        }
        if (in.isBefore(LocalDate.now())) {
            AlertUtil.showError("Error", "Check-in cannot be in the past.");
            return;
        }

        int roomId;
        try { roomId = Integer.parseInt(idTxt); }
        catch (NumberFormatException e) { AlertUtil.showError("Error", "Invalid Room ID."); return; }

        Room room = service.getRoomById(roomId);
        if (room == null) { AlertUtil.showError("Error", "Room not found."); return; }

        Customer c = service.getCustomerById(customerId);
        if (c == null) { AlertUtil.showError("Error", "Customer not found."); return; }

        if (!AlertUtil.showConfirm("Confirm Booking",
                "Book Room #" + roomId + " (" + room.getType() + ")?\n"
                + "From: " + in + " To: " + out)) return;

        synchronized (service) {
            Booking bk = service.bookRoom(customerId, c.getName(), roomId, in, out);
            if (bk != null) {
                AlertUtil.showInfo("Booking Confirmed!",
                    "Booking ID: #" + bk.getBookingId()
                    + "\nRoom: #" + roomId
                    + "\nCheck-in: " + in
                    + "\nCheck-out: " + out);
                bookRoomIdField.clear();
                bookingSummaryLabel.setText("");
                refreshAll();
            } else {
                AlertUtil.showError("Booking Failed",
                    "Room is not available for the selected dates.\nPlease choose different dates or room.");
            }
        }
    }

    @FXML
    private void handleCheckOut() {
        String txt = checkoutBkIdField.getText().trim();
        if (txt.isEmpty()) { AlertUtil.showError("Error", "Select or enter a Booking ID."); return; }
        try {
            int bookingId = Integer.parseInt(txt);
            Booking booking = service.getAllBookings().stream()
                .filter(b -> b.getBookingId() == bookingId && b.getCustomerId() == customerId)
                .findFirst().orElse(null);

            if (booking == null) {
                AlertUtil.showError("Error", "Booking not found or doesn't belong to you.");
                return;
            }
            if (!"ACTIVE".equals(booking.getStatus())) {
                AlertUtil.showError("Error", "This booking is not active.");
                return;
            }
            if (!AlertUtil.showConfirm("Confirm Checkout", "Check out from booking #" + bookingId + "?")) return;

            Bill bill = service.checkOut(bookingId);
            if (bill != null) {
                billArea.setText(bill.toReceiptString());
                AlertUtil.showInfo("Checkout Successful!",
                    "Thank you for your stay!\nTotal Amount: ₹" + bill.getTotalAmount());
                checkoutBkIdField.clear();
                refreshAll();
            } else {
                AlertUtil.showError("Error", "Checkout failed.");
            }
        } catch (NumberFormatException e) {
            AlertUtil.showError("Error", "Booking ID must be a number.");
        }
    }

    @FXML
    private void handleRefresh() {
        refreshAll();
    }

    @FXML
    private void handleLogout() {
        MainApp.showLoginScreen();
    }
}