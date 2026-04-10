package com.hotel.util;

import com.hotel.model.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * FileHandler manages all file I/O operations for persistent storage.
 * All methods are synchronized to ensure thread-safe file access.
 */
public class FileHandler {

    private static final String DATA_DIR = "data";
    private static final String ROOMS_FILE = DATA_DIR + "/rooms.txt";
    private static final String BOOKINGS_FILE = DATA_DIR + "/bookings.txt";
    private static final String CUSTOMERS_FILE = DATA_DIR + "/customers.txt";
    private static final String BILLS_FILE = DATA_DIR + "/bills.txt";

    static {
        // Ensure data directory exists on class load
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    // ─── ROOMS ────────────────────────────────────────────────────────────────

    public synchronized static HashMap<Integer, Room> loadRooms() {
        HashMap<Integer, Room> rooms = new HashMap<>();
        File f = new File(ROOMS_FILE);
        if (!f.exists()) {
            seedDefaultRooms(rooms);
            saveRooms(rooms);
            return rooms;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    Room r = Room.fromFileString(line);
                    rooms.put(r.getRoomId(), r);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading rooms: " + e.getMessage());
        }
        if (rooms.isEmpty()) {
            seedDefaultRooms(rooms);
            saveRooms(rooms);
        }
        return rooms;
    }

    public synchronized static void saveRooms(HashMap<Integer, Room> rooms) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            pw.println("# roomId|type|pricePerDay|available");
            for (Room r : rooms.values()) {
                pw.println(r.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving rooms: " + e.getMessage());
        }
    }

    private static void seedDefaultRooms(HashMap<Integer, Room> rooms) {
        Room[] defaults = {
            new Room(101, "Single",  1500.0, true),
            new Room(102, "Single",  1500.0, true),
            new Room(103, "Double",  2500.0, true),
            new Room(104, "Double",  2500.0, true),
            new Room(105, "Deluxe",  4500.0, true),
            new Room(106, "Deluxe",  4500.0, true),
            new Room(107, "Single",  1800.0, true),
            new Room(108, "Double",  3000.0, true),
            new Room(109, "Deluxe",  5000.0, true),
            new Room(110, "Single",  1600.0, true),
        };
        for (Room r : defaults) rooms.put(r.getRoomId(), r);
    }

    // ─── CUSTOMERS ────────────────────────────────────────────────────────────

    public synchronized static HashMap<Integer, Customer> loadCustomers() {
        HashMap<Integer, Customer> customers = new HashMap<>();
        File f = new File(CUSTOMERS_FILE);
        if (!f.exists()) return customers;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    Customer c = Customer.fromFileString(line);
                    customers.put(c.getCustomerId(), c);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading customers: " + e.getMessage());
        }
        return customers;
    }

    public synchronized static void saveCustomers(HashMap<Integer, Customer> customers) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CUSTOMERS_FILE))) {
            pw.println("# customerId|name|phone|email|idProof");
            for (Customer c : customers.values()) {
                pw.println(c.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving customers: " + e.getMessage());
        }
    }

    // ─── BOOKINGS ─────────────────────────────────────────────────────────────

    public synchronized static ArrayList<Booking> loadBookings() {
        ArrayList<Booking> bookings = new ArrayList<>();
        File f = new File(BOOKINGS_FILE);
        if (!f.exists()) return bookings;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    bookings.add(Booking.fromFileString(line));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading bookings: " + e.getMessage());
        }
        return bookings;
    }

    public synchronized static void saveBookings(ArrayList<Booking> bookings) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            pw.println("# bookingId|customerId|customerName|roomId|checkIn|checkOut|status");
            for (Booking b : bookings) {
                pw.println(b.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving bookings: " + e.getMessage());
        }
    }

    // ─── BILLS ────────────────────────────────────────────────────────────────

    public synchronized static ArrayList<Bill> loadBills() {
        ArrayList<Bill> bills = new ArrayList<>();
        File f = new File(BILLS_FILE);
        if (!f.exists()) return bills;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    bills.add(Bill.fromFileString(line));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading bills: " + e.getMessage());
        }
        return bills;
    }

    public synchronized static void saveBills(ArrayList<Bill> bills) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BILLS_FILE))) {
            pw.println("# billId|bookingId|customerId|customerName|roomId|roomType|days|pricePerDay|total|generatedAt");
            for (Bill b : bills) {
                pw.println(b.toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving bills: " + e.getMessage());
        }
    }

    public synchronized static void appendBillReceipt(Bill bill) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("data/receipts.txt", true))) {
            pw.println(bill.toReceiptString());
        } catch (IOException e) {
            System.err.println("Error saving receipt: " + e.getMessage());
        }
    }
}
