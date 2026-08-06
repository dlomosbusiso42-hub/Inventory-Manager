package com.thabiso.inventory.model;

/**
 * Electronics have a higher reorder threshold since they're typically
 * higher-value, slower-moving stock.
 */
public class ElectronicItem extends Item {

    private final String warrantyPeriod;

    public ElectronicItem(String id, String name, int quantity, double unitPrice, String warrantyPeriod) {
        super(id, name, quantity, unitPrice);
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    @Override
    public int getReorderThreshold() {
        return 5;
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }
}
