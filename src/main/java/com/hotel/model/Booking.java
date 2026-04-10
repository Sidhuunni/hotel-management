package com.hotel.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Booking {
    private int bookingId;
    private int customerId;
    private int roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String status; 
    private String customerName;

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Booking() {}

    public Booking(int bookingId, int customerId, String customerName, int roomId,
                   LocalDate checkInDate, LocalDate checkOutDate, String status) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = status;
    }

    public String toFileString() {
        return bookingId + "|" + customerId + "|" + customerName + "|" + roomId + "|"
                + checkInDate.format(DATE_FORMAT) + "|" + checkOutDate.format(DATE_FORMAT) + "|" + status;
    }

    public static Booking fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Booking(
            Integer.parseInt(parts[0].trim()),
            Integer.parseInt(parts[1].trim()),
            parts[2].trim(),
            Integer.parseInt(parts[3].trim()),
            LocalDate.parse(parts[4].trim(), DATE_FORMAT),
            LocalDate.parse(parts[5].trim(), DATE_FORMAT),
            parts[6].trim()
        );
    }

    public boolean overlaps(LocalDate start, LocalDate end) {
        return !checkOutDate.isBefore(start) && !checkInDate.isAfter(end)
                && "ACTIVE".equals(status);
    }

    public long getDurationDays() {
        return checkInDate.until(checkOutDate, java.time.temporal.ChronoUnit.DAYS);
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " | " + customerName + " | Room " + roomId
                + " | " + checkInDate + " to " + checkOutDate + " | " + status;
    }
}
