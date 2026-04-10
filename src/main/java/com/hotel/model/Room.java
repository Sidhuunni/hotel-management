package com.hotel.model;

public class Room {
    private int roomId;
    private String type; // Single, Double, Deluxe
    private double pricePerDay;
    private boolean available;

    public Room() {}

    public Room(int roomId, String type, double pricePerDay, boolean available) {
        this.roomId = roomId;
        this.type = type;
        this.pricePerDay = pricePerDay;
        this.available = available;
    }

    // Serialize to file line
    public String toFileString() {
        return roomId + "|" + type + "|" + pricePerDay + "|" + available;
    }

    // Deserialize from file line
    public static Room fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Room(
            Integer.parseInt(parts[0].trim()),
            parts[1].trim(),
            Double.parseDouble(parts[2].trim()),
            Boolean.parseBoolean(parts[3].trim())
        );
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getStatus() { return available ? "Available" : "Occupied"; }

    @Override
    public String toString() {
        return "Room #" + roomId + " [" + type + "] - ₹" + pricePerDay + "/day - " + getStatus();
    }
}
