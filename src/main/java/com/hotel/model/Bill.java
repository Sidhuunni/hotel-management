package com.hotel.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Bill {
    private int billId;
    private int bookingId;
    private int customerId;
    private String customerName;
    private int roomId;
    private String roomType;
    private long durationDays;
    private double pricePerDay;
    private double totalAmount;
    private LocalDateTime generatedAt;

    public static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Bill() {}

    public Bill(int billId, int bookingId, int customerId, String customerName,
                int roomId, String roomType, long durationDays, double pricePerDay, double totalAmount) {
        this.billId = billId;
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.roomType = roomType;
        this.durationDays = durationDays;
        this.pricePerDay = pricePerDay;
        this.totalAmount = totalAmount;
        this.generatedAt = LocalDateTime.now();
    }

    public String toFileString() {
        return billId + "|" + bookingId + "|" + customerId + "|" + customerName + "|"
                + roomId + "|" + roomType + "|" + durationDays + "|" + pricePerDay + "|"
                + totalAmount + "|" + generatedAt.format(DT_FORMAT);
    }

    public static Bill fromFileString(String line) {
        String[] parts = line.split("\\|");
        Bill b = new Bill(
            Integer.parseInt(parts[0].trim()),
            Integer.parseInt(parts[1].trim()),
            Integer.parseInt(parts[2].trim()),
            parts[3].trim(),
            Integer.parseInt(parts[4].trim()),
            parts[5].trim(),
            Long.parseLong(parts[6].trim()),
            Double.parseDouble(parts[7].trim()),
            Double.parseDouble(parts[8].trim())
        );
        if (parts.length > 9) {
            b.generatedAt = LocalDateTime.parse(parts[9].trim(), DT_FORMAT);
        }
        return b;
    }

    public String toReceiptString() {
        String line = "=" .repeat(45);
        return line + "\n" +
               "       GRAND HOTEL - BILL RECEIPT\n" +
               line + "\n" +
               String.format("Bill ID    : #%d\n", billId) +
               String.format("Booking ID : #%d\n", bookingId) +
               String.format("Customer   : %s (ID: %d)\n", customerName, customerId) +
               String.format("Room       : #%d (%s)\n", roomId, roomType) +
               line + "\n" +
               String.format("Price/Day  : ₹%.2f\n", pricePerDay) +
               String.format("Duration   : %d day(s)\n", durationDays) +
               line + "\n" +
               String.format("TOTAL BILL : ₹%.2f\n", totalAmount) +
               line + "\n" +
               String.format("Generated  : %s\n", generatedAt.format(DT_FORMAT)) +
               line + "\n" +
               "    Thank you for staying with us!\n" +
               line + "\n";
    }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public long getDurationDays() { return durationDays; }
    public void setDurationDays(long durationDays) { this.durationDays = durationDays; }

    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public String getFormattedDate() {
        return generatedAt != null ? generatedAt.format(DT_FORMAT) : "";
    }

    @Override
    public String toString() {
        return "Bill #" + billId + " | Booking #" + bookingId + " | " + customerName
                + " | Room " + roomId + " | ₹" + totalAmount;
    }
}
