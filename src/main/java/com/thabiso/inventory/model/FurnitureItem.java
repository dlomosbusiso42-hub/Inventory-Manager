package com.thabiso.inventory.model;

/**
 * Furniture is bulky, low-turnover stock — small reorder threshold.
 */
public class FurnitureItem extends Item {

    private final String material;

    public FurnitureItem(String id, String name, int quantity, double unitPrice, String material) {
        super(id, name, quantity, unitPrice);
        this.material = material;
    }

    public String getMaterial() {
        return material;
    }

    @Override
    public int getReorderThreshold() {
        return 2;
    }

    @Override
    public String getCategory() {
        return "Furniture";
    }
}
