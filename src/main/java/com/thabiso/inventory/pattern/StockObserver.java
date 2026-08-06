package com.thabiso.inventory.pattern;

import com.thabiso.inventory.model.Item;

/**
 * Observer Pattern: anything that needs to react to a stock level
 * change implements this. Decouples the InventoryService (subject)
 * from whatever consumes the alert (console logger, email, Slack, etc).
 */
public interface StockObserver {
    void onLowStock(Item item);
}
