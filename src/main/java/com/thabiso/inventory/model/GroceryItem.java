package com.thabiso.inventory.model;

/**
 * Groceries move fast and spoil, so they get a higher reorder threshold
 * and an expiry date to track.
 */
public class GroceryItem extends Item {

    private final String expiryDate; // stored as ISO string (yyyy-MM-dd) to keep this beginner-friendly

    public GroceryItem(String id, String name, int quantity, double unitPrice, String expiryDate) {
        super(id, name, quantity, unitPrice);
        this.expiryDate = expiryDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    @Override
    public int getReorderThreshold() {
        return 20;
    }

    @Override
    public String getCategory() {
        return "Grocery";
    }
}
