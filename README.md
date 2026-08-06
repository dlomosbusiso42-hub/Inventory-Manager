# Inventory Manager (Java)

A console-based inventory management system built as a strong portfolio
project to demonstrate solid object-oriented design in Java. It highlights
core software engineering skills such as abstraction, inheritance, clean
service-layer design, and two classic design patterns (Factory and Observer),
with optional MySQL persistence via JDBC.

## Why I built this

This project was designed to showcase practical Java programming ability in a
way that is easy to understand and explain. It focuses on clear architecture,
clean class responsibilities, and real-world concepts like inventory tracking,
low-stock alerts, and persistence — all without relying on a framework to hide
basic implementation details.

## Features

- **Abstract `Item` base class** with three concrete subtypes
  (`ElectronicItem`, `GroceryItem`, `FurnitureItem`), each with its own
  reorder threshold logic
- **Factory Pattern** (`ItemFactory`) — creates the correct item subtype
  without the caller needing to know concrete classes
- **Observer Pattern** (`StockObserver` / `ConsoleAlertObserver`) — low-stock
  alerts are pushed to any registered observer, decoupled from the inventory
  logic itself
- **JDBC persistence** to MySQL (optional — app runs fully in-memory if no DB
  is configured, so it's demo-ready with zero setup)
- **JUnit 5 test suite** covering the service layer

## Tech stack

Java 17+, Maven, JDBC (MySQL Connector/J), JUnit 5

## Getting started

### Run without a database (fastest)

```bash
mvn compile exec:java -Dexec.mainClass="com.thabiso.inventory.Main"
```

or build a runnable jar:

```bash
mvn package
java -jar target/inventory-manager.jar
```

### Run with MySQL persistence

1. Create a database:
   ```sql
   CREATE DATABASE inventory_db;
   ```
2. Set environment variables:
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/inventory_db"
   export DB_USER="root"
   export DB_PASSWORD="your_password"
   ```
3. Run the jar as above. The schema is created automatically on first run.

## Project structure

```
src/main/java/com/thabiso/inventory/
├── Main.java                  # Console entry point / menu
├── model/
│   ├── Item.java               # Abstract base class
│   ├── ElectronicItem.java
│   ├── GroceryItem.java
│   └── FurnitureItem.java
├── pattern/
│   ├── ItemFactory.java        # Factory Pattern
│   ├── StockObserver.java      # Observer Pattern (interface)
│   └── ConsoleAlertObserver.java
├── service/
│   └── InventoryService.java   # Core business logic, Subject in Observer pattern
└── util/
    └── DatabaseConnection.java # JDBC connection + schema setup

src/test/java/com/thabiso/inventory/
└── InventoryServiceTest.java   # JUnit 5 tests
```

## Sample usage

```
1. Add item
2. List all items
3. Update quantity
4. Remove item
5. Show low-stock items
6. Show total inventory value
0. Exit
```

## Possible extensions

- Load existing items from the database on startup (currently new-session-only)
- REST API wrapper using Spring Boot
- Email-based `StockObserver` implementation instead of console-only

## Author

Thabiso Nzalo — [Thabiso Nzalo Web Development](https://github.com/)
