package com.thabiso.inventory.pattern;

import com.thabiso.inventory.model.Item;

/**
 * Concrete observer that prints a low-stock warning to the console.
 * Swapping this for an EmailAlertObserver later requires zero changes
 * to InventoryService - that's the whole point of the pattern.
 */
public class ConsoleAlertObserver implements StockObserver {

    @Override
    public void onLowStock(Item item) {
        System.out.printf("  ⚠ ALERT: '%s' (%s) is low on stock — only %d left (reorder threshold: %d)%n",
                item.getName(), item.getId(), item.getQuantity(), item.getReorderThreshold());
    }
}
