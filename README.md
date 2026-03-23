# GameVault — Video Game Store Management System

A full-featured desktop gaming store application built with **Java 21 + JavaFX 26 + SQLite**, demonstrating clean 3-layer OOP architecture with multiple windows, role-based login, product filtering, shopping cart, checkout, and a complete admin panel.

---

## Features

### Customer
- **Login & Sign Up** — account creation with input validation and SHA-256 password hashing
- **Store Browse** — 18 pre-loaded products across games, controllers, headsets, keyboards, monitors and chairs
- **Advanced Filters** — search by name, filter by category, platform (PC / PS5 / XBOX / Nintendo), genre, sort by price / rating / newest
- **Shopping Cart** — add items, adjust quantities, remove items, real-time total calculation
- **Checkout** — stock validation, order creation, automatic stock decrement on purchase
- **Order History** — full itemised breakdown of all past orders
- **Profile Page** — view account details

### Admin
- **Dashboard** — live stats: total products, customers, revenue, completed orders, low stock warnings
- **Product Management** — full CRUD (add, edit, delete) with all product fields
- **Customer List** — view all registered customer accounts
- **Order Management** — view all orders across all customers with itemised details

---

## Architecture — 3-Layer OOP Design

```
src/main/java/com/gamevault/
│
├── models/                        ← OOP domain classes
│   ├── User.java                  ← User entity with role checking (isAdmin())
│   ├── Product.java               ← Computed: getStockStatus(), getRatingStars(), getFormattedPrice()
│   ├── Order.java                 ← calculateTotal(), getTotalItems(), getFormattedTotal()
│   └── OrderItem.java             ← getSubtotal(), getFormattedSubtotal()
│
├── dataLayer/                     ← SQLite access only — no business logic here
│   ├── DatabaseHelper.java        ← Creates all tables + seeds 18 demo products on first run
│   ├── UserRepository.java        ← User CRUD + credential lookup
│   ├── ProductRepository.java     ← Product CRUD + dynamic filter/search query builder
│   └── OrderRepository.java       ← Order creation with full SQL transaction management
│
├── logicLayer/                    ← Business rules, validation, application state
│   ├── AuthService.java           ← Singleton: login, register, session (currentUser)
│   ├── StoreService.java          ← Singleton: in-memory cart, checkout, stock validation
│   └── AdminService.java          ← Singleton: product/user management, dashboard statistics
│
└── presentationLayer/
    └── controllers/
        ├── MainApp.java           ← JavaFX entry point, scene/window switching
        ├── LoginScreen.java       ← Login tab + Sign Up tab with full validation
        ├── StoreScreen.java       ← Customer store: browse, cart, orders, profile
        └── AdminScreen.java       ← Admin panel: dashboard, products, users, orders
```

---

## OOP Concepts Demonstrated

| Concept | Where |
|---|---|
| Encapsulation | All model fields private with getters/setters |
| Computed properties | `Product.getStockStatus()`, `Product.getRatingStars()`, `Order.calculateTotal()` |
| Singleton pattern | `AuthService`, `StoreService`, `AdminService` — one shared instance per session |
| Separation of concerns | Presentation never touches the DB; Logic never builds UI |
| Java Records (Java 21) | `LoginResult`, `RegisterResult`, `CheckoutResult`, `DashboardStats` |
| Streams & lambdas | Cart total calculation, order item counting, table column factories |
| Transaction management | `OrderRepository` uses SQL transactions to keep orders and stock in sync |
| Dynamic query building | `ProductRepository.search()` builds WHERE clauses at runtime from filter inputs |

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application language |
| JavaFX 26 | GUI framework — scene graph, CSS styling, event handling |
| SQLite (sqlite-jdbc 3.45) | Embedded local database — no server required |
| Maven | Build tool and dependency management |
| IntelliJ IDEA Community | IDE |

---

## Getting Started

### Prerequisites
| Tool | Download |
|---|---|
| JDK 21+ | [adoptium.net](https://adoptium.net) |
| JavaFX 26 SDK | [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx) — download Windows SDK, unzip to a permanent folder |
| IntelliJ IDEA Community | [jetbrains.com/idea](https://jetbrains.com/idea/download) |

### Setup

**1. Clone the repo**
```bash
git clone https://github.com/Mzingeli10/gamevault-store.git
cd gamevault-store
```

**2. Open in IntelliJ**
- File → Open → select the `GameVault` folder
- Wait for Maven to download dependencies (progress bar at bottom)

**3. Configure JavaFX VM options (one time)**
- Run → Edit Configurations → + → Application
- **Main class:** `com.gamevault.presentationLayer.controllers.MainApp`
- **VM options:**
```
--module-path "PATH_TO_YOUR_JAVAFX\javafx-sdk-26\lib" --add-modules javafx.controls,javafx.fxml
```
Replace `PATH_TO_YOUR_JAVAFX` with where you unzipped the JavaFX SDK.

**4. Run**

Press **Shift + F10** or click the green play button.

The `GameVault.db` SQLite database is created automatically on first run with 18 demo products and 2 demo accounts.

---

## Demo Accounts

| Role | Username | Password | Access |
|------|----------|----------|--------|
| Admin | `admin` | `admin123` | Full admin panel + store |
| Customer | `mzingeli` | `pass123` | Store, cart, orders |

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

[GitHub](https://github.com/Mzingeli10) 
