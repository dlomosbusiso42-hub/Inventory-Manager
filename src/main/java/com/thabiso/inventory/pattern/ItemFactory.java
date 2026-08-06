package com.thabiso.inventory.pattern;

import com.thabiso.inventory.model.ElectronicItem;
import com.thabiso.inventory.model.FurnitureItem;
import com.thabiso.inventory.model.GroceryItem;
import com.thabiso.inventory.model.Item;

/**
 * Factory Pattern: centralises the logic of creating the correct
 * Item subtype, so calling code never needs to know the concrete
 * classes or use "new" directly. Makes adding a new item type a
 * one-place change (add a case here, add the class) instead of
 * hunting through the whole codebase.
 */
public class ItemFactory {

    public enum ItemType {
        ELECTRONIC, GROCERY, FURNITURE
    }

    private ItemFactory() {
        // static factory, no instances needed
    }

    public static Item createItem(ItemType type, String id, String name, int quantity,
                                   double unitPrice, String extraAttribute) {
        return switch (type) {
            case ELECTRONIC -> new ElectronicItem(id, name, quantity, unitPrice, extraAttribute);
            case GROCERY -> new GroceryItem(id, name, quantity, unitPrice, extraAttribute);
            case FURNITURE -> new FurnitureItem(id, name, quantity, unitPrice, extraAttribute);
        };
    }
}
