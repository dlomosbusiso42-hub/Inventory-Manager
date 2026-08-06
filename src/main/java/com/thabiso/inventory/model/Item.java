package com.thabiso.inventory.model;

/**
 * Abstract base class for all inventory items.
 * Demonstrates encapsulation and inheritance.
 */
public abstract class Item {

    private final String id;
    private String name;
    private int quantity;
    private double unitPrice;

    protected Item(String id, String name, int quantity, double unitPrice) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
        this.unitPrice = unitPrice;
    }

    public double getTotalValue() {
        return quantity * unitPrice;
    }

    /**
     * Each concrete item type defines its own low-stock threshold behaviour.
     * This is what makes the Observer-based alert system meaningful —
     * different categories of stock have different urgency levels.
     */
    public abstract int getReorderThreshold();

    public abstract String getCategory();

    public boolean isLowStock() {
        return quantity <= getReorderThreshold();
    }

    @Override
    public String toString() {
        return String.format("[%s] %-20s | Qty: %-5d | Price: R%-8.2f | Category: %s%s",
                id, name, quantity, unitPrice, getCategory(),
                isLowStock() ? "  ⚠ LOW STOCK" : "");
    }
}
