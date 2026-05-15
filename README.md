# Polymerchism — Retail Management System

A JavaFX desktop application for managing a small merchandise store. Built as the final project for **CMSC 22** (Object-Oriented Programming).

---

## Group Members

- Kristelle Dela Cruz
- Member 2 *(replace with actual name)*
- Member 3 *(replace with actual name)*

---

## Project Description

Polymerchism is a point-of-sale and inventory management system for a themed merch store that sells OOP-concept branded items (Abstraction, Encapsulation, Inheritance). The system supports two user roles — **Manager** and **Cashier** — each with their own dashboard and set of actions.

The project was designed to demonstrate core OOP principles:
- **Abstraction** — `User`, `Item`, and `Product` base classes define shared behavior
- **Encapsulation** — all domain objects expose only what is necessary through getters/setters
- **Inheritance** — `Manager` and `Cashier` extend `User`; `BaseMaterial` and `Product` extend `Item`
- **Polymorphism** — the system name itself; `Item` references are used uniformly in the inventory regardless of whether the object is a `BaseMaterial` or `Product`

---

## Features

### Manager
- **Dashboard** — overview of total sales, cash balance, top-selling products, and recent transactions
- **Inventory** — view base material stock; restock raw materials; convert base materials into finished products (with printing cost)
- **Menu** — view all products, toggle availability, add new products
- **Cash Flow** — full transaction ledger with running balance; manual cash injection
- **Users** — add/remove cashier accounts

### Cashier
- **Sell Merch** — browse the product menu, add to cart, process payment, print receipt
- **View Inventory** — read-only view of current product and base material stock
- **Cash Flow** — read-only view of the transaction history

---

## Architecture

The project follows a layered **MVC (Model-View-Controller)** pattern with no FXML — all UI is built programmatically in Java.

```
src/
├── main/           # Application entry point (Main.java)
├── model/
│   ├── inventory/  # BaseMaterial, Item, Inventory, MaterialRequirement
│   ├── menu/       # Product, Menu, ProductType, ItemSize
│   ├── sales/      # Order, OrderEntry, Transaction, TransactionType
│   └── user/       # User, Manager, Cashier, UserRole
├── view/           # Pure-Java JavaFX UI builders (no FXML)
│   ├── Styles.java         # Centralized inline style constants
│   ├── SidebarView.java    # Shared nav sidebar with active-page highlight
│   └── ...
├── controller/     # Scene logic and user interaction handlers
└── util/
    ├── AppSystem.java          # Business logic singleton
    ├── SceneManager.java       # Stage/scene switching singleton
    └── PersistenceHandler.java # Read/write .txt data files
```

**Key singletons:**
- `AppSystem` — holds all in-memory state (inventory, menu, users, transactions) and exposes all business operations
- `SceneManager` — wraps the JavaFX `Stage`; all screen transitions go through `switchTo()`

---

## Data Persistence

All data is stored as pipe-delimited `.txt` files in the `data/` directory. Files are loaded at startup and written back after every state-changing operation.

| File | Contents |
|---|---|
| `data/inventory.txt` | Base material stock (shirts, tote bags, pins) |
| `data/menu.txt` | Finished products with stock, pricing, and material requirements |
| `data/orders.txt` | Completed sales orders |
| `data/order_entries.txt` | Line items per order |
| `data/transactions.txt` | Full cash flow ledger with running balance |
| `data/users.txt` | User accounts (hashed passwords not implemented — plain text for demo) |

---

## Default Credentials

| Role | Username | Password |
|---|---|---|
| Manager | `manager` | `manager123` |
| Cashier | `cashier` | `cashier123` |

---

## How to Run

### Prerequisites
- Java 17 or later
- JavaFX SDK 17 or later

### In VS Code (with Extension Pack for Java)
1. Open the project folder in VS Code
2. Ensure `src/module-info.java` is present (it declares the `polymerchism` module)
3. Run `src/main/Main.java`

### From the command line
```bash
javac --module-source-path src -d bin $(find src -name "*.java")
java --module-path bin:path/to/javafx/lib --add-modules javafx.controls,javafx.graphics -m polymerchism/main.Main
```

> The application launches maximized. Minimum supported window size is 1200×700.

---

## Product Catalog

Products are grouped by **theme** and **type**:

| Theme | Tee (S/M/L) | Tote Bag | Button Pin |
|---|---|---|---|
| Abstraction | ✓ | ✓ | ✓ |
| Encapsulation | ✓ | ✓ | ✓ |
| Inheritance | ✓ | ✓ | ✓ |

Each finished product is made by converting a base material (plain shirt/tote/pin) plus a printing fee.

---

## Course

**CMSC 22 — Object-Oriented Programming**  
University of the Philippines Visayas
