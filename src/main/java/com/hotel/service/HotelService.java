package com.hotel.service;

import com.hotel.model.*;
import com.hotel.util.FileHandler;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * HotelService is the central service layer managing all business logic.
 * Uses Java Collections Framework for in-memory data management.
 * All booking/room-modification methods are synchronized for thread safety.
 */
public class HotelService {

    // ─── In-Memory Collections (Java Collections Framework) ───────────────────
    private HashMap<Integer, Room>     rooms;
    private HashMap<Integer, Customer> customers;
    private ArrayList<Booking>         bookings;
    private ArrayList<Bill>            bills;

    // ID counters
    private int nextCustomerId;
    private int nextBookingId;
    private int nextBillId;

    // Singleton instance
    private static HotelService instance;

    private HotelService() {
        loadAll();
    }

    public static synchronized HotelService getInstance() {
        if (instance == null) instance = new HotelService();
        return instance;
    }

    // ─── Load All Data ────────────────────────────────────────────────────────

    private void loadAll() {
        rooms     = FileHandler.loadRooms();
        customers = FileHandler.loadCustomers();
        bookings  = FileHandler.loadBookings();
        bills     = FileHandler.loadBills();

        nextCustomerId = customers.keySet().stream().mapToInt(i -> i).max().orElse(0) + 1;
        nextBookingId  = bookings.stream().mapToInt(Booking::getBookingId).max().orElse(0) + 1;
        nextBillId     = bills.stream().mapToInt(Bill::getBillId).max().orElse(0) + 1;
    }

    // ─── ROOM OPERATIONS ──────────────────────────────────────────────────────

    public synchronized List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public synchronized List<Room> getAvailableRooms() {
        return rooms.values().stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public synchronized List<Room> getRoomsByType(String type) {
        return rooms.values().stream()
                .filter(r -> r.getType().equalsIgnoreCase(type) && r.isAvailable())
                .collect(Collectors.toList());
    }

    public synchronized Room getRoomById(int roomId) {
        return rooms.get(roomId);
    }

    public synchronized boolean addRoom(Room room) {
        if (rooms.containsKey(room.getRoomId())) return false;
        rooms.put(room.getRoomId(), room);
        FileHandler.saveRooms(rooms);
        return true;
    }

    public synchronized boolean updateRoom(Room room) {
        if (!rooms.containsKey(room.getRoomId())) return false;
        rooms.put(room.getRoomId(), room);
        FileHandler.saveRooms(rooms);
        return true;
    }

    public synchronized boolean deleteRoom(int roomId) {
        boolean hasActive = bookings.stream()
                .anyMatch(b -> b.getRoomId() == roomId && "ACTIVE".equals(b.getStatus()));
        if (hasActive) return false;
        rooms.remove(roomId);
        FileHandler.saveRooms(rooms);
        return true;
    }

    // ─── CUSTOMER OPERATIONS ─────────────────────────────────────────────────

    public synchronized List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    public synchronized Customer getCustomerById(int id) {
        return customers.get(id);
    }

    public synchronized Customer addCustomer(String name, String phone, String email, String idProof) {
        Customer c = new Customer(nextCustomerId++, name, phone, email, idProof);
        customers.put(c.getCustomerId(), c);
        FileHandler.saveCustomers(customers);
        return c;
    }

    // ─── BOOKING OPERATIONS ──────────────────────────────────────────────────

    public synchronized List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public synchronized List<Booking> getActiveBookings() {
        return bookings.stream()
                .filter(b -> "ACTIVE".equals(b.getStatus()))
                .collect(Collectors.toList());
    }

    public synchronized List<Booking> getBookingsByCustomer(int customerId) {
        return bookings.stream()
                .filter(b -> b.getCustomerId() == customerId)
                .collect(Collectors.toList());
    }

    public synchronized List<Booking> getBookingsSortedByDate() {
        return bookings.stream()
                .sorted(Comparator.comparing(Booking::getCheckInDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Books a room - synchronized to prevent double-booking race conditions.
     * Returns the created Booking, or null if the room is unavailable.
     */
    public synchronized Booking bookRoom(int customerId, String customerName,
                                         int roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = rooms.get(roomId);
        if (room == null || !room.isAvailable()) return null;

        // Check for overlapping bookings
        boolean conflict = bookings.stream()
                .filter(b -> b.getRoomId() == roomId)
                .anyMatch(b -> b.overlaps(checkIn, checkOut));
        if (conflict) return null;

        // Create booking
        Booking booking = new Booking(
            nextBookingId++, customerId, customerName, roomId,
            checkIn, checkOut, "ACTIVE"
        );
        bookings.add(booking);

        // Mark room as occupied
        room.setAvailable(false);

        // Persist
        FileHandler.saveBookings(bookings);
        FileHandler.saveRooms(rooms);

        return booking;
    }

    /**
     * Checks out a customer: generates bill, updates statuses, persists data.
     */
    public synchronized Bill checkOut(int bookingId) {
        Booking booking = bookings.stream()
                .filter(b -> b.getBookingId() == bookingId && "ACTIVE".equals(b.getStatus()))
                .findFirst().orElse(null);
        if (booking == null) return null;

        Room room = rooms.get(booking.getRoomId());
        if (room == null) return null;

        // Calculate bill
        long days = Math.max(1, booking.getDurationDays());
        double total = days * room.getPricePerDay();

        Bill bill = new Bill(
            nextBillId++,
            booking.getBookingId(),
            booking.getCustomerId(),
            booking.getCustomerName(),
            room.getRoomId(),
            room.getType(),
            days,
            room.getPricePerDay(),
            total
        );

        // Update statuses
        booking.setStatus("CHECKED_OUT");
        room.setAvailable(true);

        // Store bill
        bills.add(bill);

        // Persist all
        FileHandler.saveBookings(bookings);
        FileHandler.saveRooms(rooms);
        FileHandler.saveBills(bills);
        FileHandler.appendBillReceipt(bill);

        return bill;
    }

    // ─── BILL OPERATIONS ─────────────────────────────────────────────────────

    public synchronized List<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }

    public synchronized List<Bill> getBillsSortedByAmount() {
        return bills.stream()
                .sorted(Comparator.comparingDouble(Bill::getTotalAmount).reversed())
                .collect(Collectors.toList());
    }

    public synchronized Bill getBillByBookingId(int bookingId) {
        return bills.stream()
                .filter(b -> b.getBookingId() == bookingId)
                .findFirst().orElse(null);
    }

    // ─── STATISTICS ──────────────────────────────────────────────────────────

    public synchronized int getTotalRooms()     { return rooms.size(); }
    public synchronized int getAvailableCount() { return (int) rooms.values().stream().filter(Room::isAvailable).count(); }
    public synchronized int getOccupiedCount()  { return getTotalRooms() - getAvailableCount(); }
    public synchronized int getActiveBookingsCount() { return (int) bookings.stream().filter(b -> "ACTIVE".equals(b.getStatus())).count(); }
    public synchronized double getTotalRevenue() {
        return bills.stream().mapToDouble(Bill::getTotalAmount).sum();
    }

    // ─── SEARCH ──────────────────────────────────────────────────────────────

    public synchronized List<Room> searchRooms(String type, Double maxPrice) {
        return rooms.values().stream()
                .filter(r -> r.isAvailable())
                .filter(r -> type == null || type.isEmpty() || r.getType().equalsIgnoreCase(type))
                .filter(r -> maxPrice == null || r.getPricePerDay() <= maxPrice)
                .sorted(Comparator.comparingDouble(Room::getPricePerDay))
                .collect(Collectors.toList());
    }
}
