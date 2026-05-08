# Hotel Reservation System

A Java SE desktop Hotel Reservation System using JavaFX and SQLite, built with layered MVC-style architecture and OOP/SOLID principles.

## Architecture

```
JavaFX UI (Views) → Controllers → Service Layer → DAO Interfaces → SQLite DAO Implementations → SQLite Database
```

### Package Structure

- **model** - Domain entities (User, Customer, Room, Reservation, Payment) and enums (RoomType, RoomStatus, ReservationStatus, PaymentMethod)
- **dao** - DAO interfaces (UserDAO, CustomerDAO, RoomDAO, ReservationDAO, PaymentDAO)
- **dao.sqlite** - SQLite implementations
- **service** - Business logic (AuthService, CustomerService, RoomService, ReservationService, PaymentService)
- **util** - SQLiteConnectionManager (singleton), DatabaseInitializer
- **ui.view** - JavaFX application and screens

### Database Tables

- **users** - user_id, username, password_hash, full_name, is_active
- **customers** - customer_id, full_name, phone, email, id_number
- **rooms** - room_id, room_number, room_type, price_per_night, status
- **reservations** - reservation_id, customer_id, room_id, check_in_date, check_out_date, status
- **payments** - payment_id, reservation_id, amount, method, payment_date

## Running the Application

### Default Login

- **Username:** admin  
- **Password:** admin  

(Seeded automatically on first run if no users exist.)

### Compile & Run

```bash
# Compile
javac --module-path "<JAVAFX_LIB_PATH>" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "<JAVAFX_LIB>/*" -d bin -sourcepath src src/model/*.java src/util/*.java src/dao/*.java src/dao/sqlite/*.java src/service/*.java src/ui/view/HotelReservationApp.java src/App.java

# Run
java --module-path "<JAVAFX_LIB_PATH>" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "bin;<SQLITE_JAR>;<JAVAFX_JARS>" App
```

Or run from VS Code using the configured Java project settings.

## Features

- **Login** - Username/password authentication
- **Dashboard** - Overview statistics
- **Room Management** - Add rooms (SINGLE, DOUBLE, SUITE), view, delete
- **Customer Management** - Add, edit, delete customers
- **Reservation Management** - Create reservations, check-in, check-out, cancel (with room availability validation)
- **Payment Management** - Record payments against reservations

## OOP & SOLID

- **Encapsulation** - Private fields in models
- **Abstraction** - DAO interfaces, Service layer
- **Single Responsibility** - Each class has one purpose
- **Open/Closed** - Extensible via interfaces
- **Liskov Substitution** - SQLite DAOs replaceable by other implementations
- **Interface Segregation** - Focused DAO interfaces
- **Dependency Inversion** - Services depend on DAO interfaces, not implementations
