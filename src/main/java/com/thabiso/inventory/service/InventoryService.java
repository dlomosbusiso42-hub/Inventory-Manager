package com.thabiso.inventory.service;

import com.thabiso.inventory.model.ElectronicItem;
import com.thabiso.inventory.model.Item;
import com.thabiso.inventory.pattern.StockObserver;
import com.thabiso.inventory.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Core business logic for the inventory system.
 * Acts as the "Subject" in the Observer pattern - holds a list of
 * observers and notifies them whenever stock drops to a low level.
 *
 * Persistence to MySQL is attempted on every write; if the DB is
 * unavailable the app still works fully in-memory, so it's usable
 * for a demo/interview without requiring MySQL to be running.
 */
public class InventoryService {

    private final Map<String, Item> items = new LinkedHashMap<>();
    private final List<StockObserver> observers = new ArrayList<>();
    private final boolean persistenceEnabled;

    public InventoryService(boolean persistenceEnabled) {
        this.persistenceEnabled = persistenceEnabled;
        if (persistenceEnabled) {
            DatabaseConnection.initSchema();
            loadFromDatabase();
        }
    }

    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    public void addItem(Item item) {
        items.put(item.getId(), item);
        persist(item);
        checkStock(item);
    }

    public Optional<Item> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    public boolean removeItem(String id) {
        Item removed = items.remove(id);
        if (removed != null && persistenceEnabled) {
            deleteFromDatabase(id);
        }
        return removed != null;
    }

    public boolean updateQuantity(String id, int newQuantity) {
        Item item = items.get(id);
        if (item == null) return false;
        item.setQuantity(newQuantity);
        persist(item);
        checkStock(item);
        return true;
    }

    public Collection<Item> getAllItems() {
        return items.values();
    }

    public List<Item> getLowStockItems() {
        return items.values().stream().filter(Item::isLowStock).toList();
    }

    public double getTotalInventoryValue() {
        return items.values().stream().mapToDouble(Item::getTotalValue).sum();
    }

    private void checkStock(Item item) {
        if (item.isLowStock()) {
            observers.forEach(o -> o.onLowStock(item));
        }
    }

    private void persist(Item item) {
        if (!persistenceEnabled) return;
        String sql = """
                INSERT INTO items (id, name, category, quantity, unit_price, extra_attribute)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE name = ?, quantity = ?, unit_price = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.getId());
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getCategory());
            stmt.setInt(4, item.getQuantity());
            stmt.setDouble(5, item.getUnitPrice());
            stmt.setString(6, extraAttributeOf(item));
            stmt.setString(7, item.getName());
            stmt.setInt(8, item.getQuantity());
            stmt.setDouble(9, item.getUnitPrice());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Warning: could not save '" + item.getName() + "' to database. " + e.getMessage());
        }
    }

    private void deleteFromDatabase(String id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Warning: could not delete item from database. " + e.getMessage());
        }
    }

    private void loadFromDatabase() {
        // Kept intentionally simple: full reconstruction of subtypes from DB
        // is left as a natural extension point (documented in README).
    }

    private String extraAttributeOf(Item item) {
        return switch (item) {
            case ElectronicItem e -> e.getWarrantyPeriod();
            case com.thabiso.inventory.model.GroceryItem g -> g.getExpiryDate();
            case com.thabiso.inventory.model.FurnitureItem f -> f.getMaterial();
            default -> null;
        };
    }
}
