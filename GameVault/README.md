# GameVault — Video Game Store Management System

A full-featured desktop gaming store application built with **Java 21 + JavaFX + SQLite**, demonstrating clean 3-layer OOP architecture with multiple windows, login/signup, product filtering, shopping cart, and a complete admin panel.

---

## Features

### Customer Side
- **Login & Sign Up** — account creation with validation, password hashing (SHA-256)
- **Store Browse** — 18 pre-loaded products across games, controllers, headsets, keyboards, monitors, chairs
- **Advanced Filters** — search by name, category, platform (PC/PS5/XBOX/Nintendo), genre, sort by price/rating/newest
- **Shopping Cart** — add items, adjust quantities, remove items, real-time total
- **Checkout** — stock validation, order creation, automatic stock decrement
- **Order History** — view all past orders with itemised breakdown
- **Profile Page** — account details

### Admin Side
- **Dashboard** — live stats: total products, customers, revenue, completed orders, low stock warnings
- **Product Management** — full CRUD (add, edit, delete) with all product fields
- **Customer List** — view all registered customers
- **Order Management** — view all orders across all customers

---

## Architecture

```
src/main/java/com/gamevault/
├── models/                      ← OOP domain classes
│   ├── User.java                ← User entity with role checking
│   ├── Product.java             ← Product with computed properties (stockStatus, ratingStars)
│   ├── Order.java               ← Order with item list and total calculation
│   └── OrderItem.java           ← Individual line item with subtotal
│
├── dataLayer/                   ← SQLite access only (JDBC)
│   ├── DatabaseHelper.java      ← Table creation + 18 demo products seeded on first run
│   ├── UserRepository.java      ← User CRUD + login lookup
│   ├── ProductRepository.java   ← Product CRUD + dynamic filter/search queries
│   └── OrderRepository.java     ← Order creation with transaction management
│
├── logicLayer/                  ← Business rules, validation, state
│   ├── AuthService.java         ← Singleton: login, register, session (currentUser)
│   ├── StoreService.java        ← Singleton: cart management, checkout, order history
│   └── AdminService.java        ← Singleton: product/user management, dashboard stats
│
└── presentationLayer/
    └── controllers/
        ├── MainApp.java         ← JavaFX entry point, window/scene switching
        ├── LoginScreen.java     ← Login + Sign Up tabs
        ├── StoreScreen.java     ← Customer store (browse, cart, orders, profile)
        └── AdminScreen.java     ← Admin panel (dashboard, products, users, orders)

src/main/resources/com/gamevault/
└── styles/
    └── dark.css                 ← Full dark theme with purple accent (#6c63ff)
```

---

## OOP Concepts Demonstrated

| Concept | Where |
|---|---|
| Encapsulation | All model fields private with getters/setters |
| Computed properties | `Product.getStockStatus()`, `Product.getRatingStars()`, `Order.calculateTotal()` |
| Singleton pattern | `AuthService`, `StoreService`, `AdminService` — one instance throughout the app |
| Separation of concerns | Presentation never touches DB, Logic never touches UI |
| Records (Java 21) | `LoginResult`, `RegisterResult`, `CheckoutResult`, `DashboardStats` |
| Method references | Used throughout JavaFX table column factory lambdas |
| Streams | Cart total calculation, order item counting |

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application language |
| JavaFX 26 | GUI framework |
| SQLite (via sqlite-jdbc) | Embedded local database |
| Maven | Build & dependency management |
| IntelliJ IDEA | IDE |

---

## Getting Started

### Prerequisites
1. **JDK 21** — download from [adoptium.net](https://adoptium.net)
2. **JavaFX 26 SDK** — download from [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx), unzip to `D:\Proj\IDE\openjfx-26_windows-x64_bin-sdk\`
3. **IntelliJ IDEA Community** — download from [jetbrains.com/idea](https://jetbrains.com/idea/download)

### Opening the project
1. Open IntelliJ IDEA
2. **File → Open** → select the `GameVault` folder
3. Wait for Maven to download dependencies (bottom progress bar)

### Configuring JavaFX VM arguments (one-time setup)
1. Click **Run → Edit Configurations**
2. Select **GameVault** (or create a new Application config)
3. Set **Main class** to: `com.gamevault.presentationLayer.controllers.MainApp`
4. In **VM options** paste:
```
--module-path "D:\Proj\IDE\openjfx-26_windows-x64_bin-sdk\lib" --add-modules javafx.controls,javafx.fxml
```
5. Click **OK**

### Running
Press **Shift + F10** or click the green ▶ button.

The `GameVault.db` SQLite database is created automatically on first run with 18 demo products.

---

## Demo Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Customer | `mzingeli` | `pass123` |

---

## Database Schema

```sql
Users      (id, username, email, passwordHash, role, fullName, phone, createdAt)
Products   (id, name, description, category, platform, genre, price, stock,
            publisher, releaseYear, rating, featured)
Orders     (id, userId, status, total, createdAt)
OrderItems (id, orderId, productId, productName, unitPrice, quantity)
```

---

## Author

**Mzingeli Ncube**
3rd Year — Bachelor of Computing (Integrated Honours: Software Engineering)
Belgium Campus ITversity · Pretoria, South Africa

[GitHub](https://github.com/Mzingeli10) · [LinkedIn](#)
