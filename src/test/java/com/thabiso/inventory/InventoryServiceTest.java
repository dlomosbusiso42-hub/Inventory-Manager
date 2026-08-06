package com.thabiso.inventory;

import com.thabiso.inventory.model.Item;
import com.thabiso.inventory.pattern.ItemFactory;
import com.thabiso.inventory.pattern.StockObserver;
import com.thabiso.inventory.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {

    private InventoryService service;

    @BeforeEach
    void setUp() {
        // false = in-memory only, no MySQL required for tests
        service = new InventoryService(false);
    }

    @Test
    void addItem_storesItemAndMakesItRetrievable() {
        Item item = ItemFactory.createItem(ItemFactory.ItemType.ELECTRONIC, "E100", "Keyboard", 10, 399.99, "6 months");
        service.addItem(item);

        assertTrue(service.findById("E100").isPresent());
        assertEquals("Keyboard", service.findById("E100").get().getName());
    }

    @Test
    void updateQuantity_changesStoredQuantity() {
        service.addItem(ItemFactory.createItem(ItemFactory.ItemType.GROCERY, "G100", "Flour 2kg", 30, 45.00, "2026-11-01"));

        boolean result = service.updateQuantity("G100", 5);

        assertTrue(result);
        assertEquals(5, service.findById("G100").get().getQuantity());
    }

    @Test
    void updateQuantity_returnsFalseForUnknownId() {
        assertFalse(service.updateQuantity("DOES_NOT_EXIST", 10));
    }

    @Test
    void lowStock_triggersObserverNotification() {
        List<Item> alerted = new ArrayList<>();
        StockObserver observer = alerted::add;
        service.addObserver(observer);

        // Furniture reorder threshold is 2, so quantity of 1 should trigger an alert
        service.addItem(ItemFactory.createItem(ItemFactory.ItemType.FURNITURE, "F100", "Desk", 1, 899.00, "Wood"));

        assertEquals(1, alerted.size());
        assertEquals("F100", alerted.get(0).getId());
    }

    @Test
    void removeItem_deletesItemFromInventory() {
        service.addItem(ItemFactory.createItem(ItemFactory.ItemType.ELECTRONIC, "E200", "Monitor", 4, 1999.00, "24 months"));

        boolean removed = service.removeItem("E200");

        assertTrue(removed);
        assertTrue(service.findById("E200").isEmpty());
    }

    @Test
    void totalInventoryValue_sumsQuantityTimesPriceAcrossItems() {
        service.addItem(ItemFactory.createItem(ItemFactory.ItemType.ELECTRONIC, "E300", "Cable", 10, 20.00, "3 months"));
        service.addItem(ItemFactory.createItem(ItemFactory.ItemType.GROCERY, "G300", "Sugar 1kg", 50, 25.00, "2026-10-01"));

        assertEquals((10 * 20.00) + (50 * 25.00), service.getTotalInventoryValue(), 0.001);
    }

    @Test
    void negativeQuantity_throwsException() {
        Item item = ItemFactory.createItem(ItemFactory.ItemType.ELECTRONIC, "E400", "Charger", 5, 150.00, "12 months");
        assertThrows(IllegalArgumentException.class, () -> item.setQuantity(-1));
    }
}
