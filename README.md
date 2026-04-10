# 🏨 Grand Hotel Management System

A fully featured **JavaFX + Maven** desktop application for hotel management with file-based persistent storage and full Java Collections Framework usage.

---

## ✅ Requirements

| Tool    | Version  |
|---------|----------|
| Java    | 17+      |
| Maven   | 3.8+     |
| JavaFX  | 21.0.2 (pulled by Maven) |

---

## 🚀 How to Run

```bash
cd hotel-management
mvn clean javafx:run
```

---

## 🔐 Login Credentials

### Manager Login
- **Username:** `admin`
- **Password:** `admin123`

### Customer Login
- Register first on the "Customer Portal → Register" tab
- Your **Customer ID** will be shown after registration — save it!
- Use that ID to log in next time

---

## 🗂️ Project Structure

```
hotel-management/
├── pom.xml
├── data/                          ← Auto-created on first run
│   ├── rooms.txt
│   ├── bookings.txt
│   ├── customers.txt
│   ├── bills.txt
│   └── receipts.txt
└── src/main/
    ├── java/com/hotel/
    │   ├── MainApp.java           ← JavaFX entry point
    │   ├── model/
    │   │   ├── Room.java
    │   │   ├── Customer.java
    │   │   ├── Booking.java
    │   │   └── Bill.java
    │   ├── service/
    │   │   └── HotelService.java  ← Business logic (singleton, synchronized)
    │   ├── controller/
    │   │   ├── LoginController.java
    │   │   ├── ManagerDashboardController.java
    │   │   └── CustomerDashboardController.java
    │   └── util/
    │       ├── FileHandler.java   ← All file I/O (synchronized)
    │       └── AlertUtil.java     ← JavaFX dialog helpers
    └── resources/com/hotel/
        ├── fxml/
        │   ├── login.fxml
        │   ├── manager_dashboard.fxml
        │   └── customer_dashboard.fxml
        └── css/
            └── style.css
```

---

## 📚 Java Collections Used

| Collection                       | Purpose                          |
|----------------------------------|----------------------------------|
| `HashMap<Integer, Room>`         | In-memory room storage           |
| `HashMap<Integer, Customer>`     | In-memory customer storage       |
| `ArrayList<Booking>`             | Booking list with full history   |
| `ArrayList<Bill>`                | Bill list with receipt history   |

Operations implemented:
- ✅ Add, update, delete (rooms/customers)
- ✅ Search by type, availability, price
- ✅ Filter (stream + predicate)
- ✅ Sort bookings by date, bills by amount
- ✅ Iteration for file serialization

---

## 🔒 Thread Safety

All critical methods in `HotelService` and `FileHandler` are **`synchronized`**:

- `bookRoom()` — prevents two threads from booking the same room
- `checkOut()` — atomic status update + bill generation
- `loadRooms()`, `saveRooms()` etc. — safe concurrent file access
- Overlap detection: checks all existing bookings before confirming

---

## 💾 File Storage Format

### rooms.txt
```
# roomId|type|pricePerDay|available
101|Single|1500.0|true
105|Deluxe|4500.0|false
```

### bookings.txt
```
# bookingId|customerId|customerName|roomId|checkIn|checkOut|status
1|1|John Doe|101|2024-03-01|2024-03-05|CHECKED_OUT
2|2|Jane Smith|103|2024-03-10|2024-03-12|ACTIVE
```

### customers.txt
```
# customerId|name|phone|email|idProof
1|John Doe|9876543210|john@email.com|
```

### bills.txt
```
# billId|bookingId|customerId|customerName|roomId|roomType|days|pricePerDay|total|generatedAt
1|1|1|John Doe|101|Single|4|1500.0|6000.0|2024-03-05 14:30:00
```

---

## 🎯 Features by Role

### 👨‍💼 Manager
- **Dashboard** with live stats: total rooms, available, occupied, revenue
- **Room management**: Add / Update / Delete rooms
- **Filter rooms** by type (Single / Double / Deluxe)
- **View all bookings** (sorted by date)
- **View all customers**
- **Guest checkout** — generates bill + receipt
- **Billing tab** — full bill history sorted by amount, receipt preview

### 👤 Customer
- **Register** with name + phone (gets a unique Customer ID)
- **Login** with Customer ID
- **Browse available rooms** with type and price filters
- **Book a room** — overlap check prevents double booking
- **View my bookings** with status
- **Check out** — generates receipt inline
- **Smart auto-fill** — click a room to fill the booking form

---

## 💰 Billing Logic

```
Total = Price Per Day × Number of Days (minimum 1)
```

On checkout:
1. Booking status → `CHECKED_OUT`
2. Room status → `Available`
3. Bill record created and saved to `bills.txt`
4. Receipt appended to `receipts.txt`

---

## 🏗️ Architecture (MVC)

```
View (FXML + CSS)
    ↕
Controller (JavaFX Controllers)
    ↕
Service (HotelService — business logic, singleton)
    ↕
Util (FileHandler — persistence)
    ↕
Model (Room, Customer, Booking, Bill)
```

---

## 🔧 Seeded Default Rooms

On first run, 10 rooms are created automatically:

| Room | Type   | Price/Day |
|------|--------|-----------|
| 101  | Single | ₹1,500    |
| 102  | Single | ₹1,500    |
| 103  | Double | ₹2,500    |
| 104  | Double | ₹2,500    |
| 105  | Deluxe | ₹4,500    |
| 106  | Deluxe | ₹4,500    |
| 107  | Single | ₹1,800    |
| 108  | Double | ₹3,000    |
| 109  | Deluxe | ₹5,000    |
| 110  | Single | ₹1,600    |

---

## ❓ Troubleshooting

**`mvn` not found** → Install Maven: https://maven.apache.org/install.html

**JavaFX not rendering** → Ensure Java 17+ is set as default JDK

**Data directory issues** → The `data/` folder is created in the working directory where you run `mvn`. Always run from the project root.
