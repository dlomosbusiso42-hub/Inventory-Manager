package com.thabiso.inventory;

import com.thabiso.inventory.model.Item;
import com.thabiso.inventory.pattern.ConsoleAlertObserver;
import com.thabiso.inventory.pattern.ItemFactory;
import com.thabiso.inventory.service.InventoryService;

import java.util.Scanner;

/**
 * Console entry point. Run with: java -jar inventory-manager.jar
 *
 * Persistence to MySQL is optional - if DB_URL/DB_USER/DB_PASSWORD env
 * vars aren't set or MySQL isn't reachable, the app runs fully in-memory.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static InventoryService inventoryService;

    public static void main(String[] args) {
        boolean usePersistence = System.getenv("DB_URL") != null;
        inventoryService = new InventoryService(usePersistence);
        inventoryService.addObserver(new ConsoleAlertObserver());

        seedSampleData();

        System.out.println("=== Inventory Manager ===");
        if (!usePersistence) {
            System.out.println("(Running in-memory — set DB_URL, DB_USER, DB_PASSWORD env vars to enable MySQL persistence)");
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addItem();
                case "2" -> listItems();
                case "3" -> updateQuantity();
                case "4" -> removeItem();
                case "5" -> showLowStock();
                case "6" -> showTotalValue();
                case "0" -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("""

                1. Add item
                2. List all items
                3. Update quantity
                4. Remove item
                5. Show low-stock items
                6. Show total inventory value
                0. Exit
                Choose an option:""");
    }

    private static void addItem() {
        System.out.print("Item type (ELECTRONIC / GROCERY / FURNITURE): ");
        String typeInput = scanner.nextLine().trim().toUpperCase();
        ItemFactory.ItemType type;
        try {
            type = ItemFactory.ItemType.valueOf(typeInput);
        } catch (IllegalArgumentException e) {
            System.out.println("Unknown type.");
            return;
        }

        System.out.print("ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Quantity: ");
        int quantity = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Unit price: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print(extraAttributeLabel(type) + ": ");
        String extra = scanner.nextLine().trim();

        Item item = ItemFactory.createItem(type, id, name, quantity, price, extra);
        inventoryService.addItem(item);
        System.out.println("Added: " + item);
    }

    private static String extraAttributeLabel(ItemFactory.ItemType type) {
        return switch (type) {
            case ELECTRONIC -> "Warranty period (e.g. 12 months)";
            case GROCERY -> "Expiry date (yyyy-MM-dd)";
            case FURNITURE -> "Material";
        };
    }

    private static void listItems() {
        if (inventoryService.getAllItems().isEmpty()) {
            System.out.println("No items in inventory.");
            return;
        }
        inventoryService.getAllItems().forEach(System.out::println);
    }

    private static void updateQuantity() {
        System.out.print("Item ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("New quantity: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        boolean updated = inventoryService.updateQuantity(id, qty);
        System.out.println(updated ? "Updated." : "Item not found.");
    }

    private static void removeItem() {
        System.out.print("Item ID: ");
        String id = scanner.nextLine().trim();
        boolean removed = inventoryService.removeItem(id);
        System.out.println(removed ? "Removed." : "Item not found.");
    }

    private static void showLowStock() {
        var lowStock = inventoryService.getLowStockItems();
        if (lowStock.isEmpty()) {
            System.out.println("No low-stock items.");
        } else {
            lowStock.forEach(System.out::println);
        }
    }

    private static void showTotalValue() {
        System.out.printf("Total inventory value: R%.2f%n", inventoryService.getTotalInventoryValue());
    }

    private static void seedSampleData() {
        inventoryService.addItem(ItemFactory.createItem(
                ItemFactory.ItemType.ELECTRONIC, "E001", "Wireless Mouse", 15, 249.99, "12 months"));
        inventoryService.addItem(ItemFactory.createItem(
                ItemFactory.ItemType.GROCERY, "G001", "Rice 5kg", 8, 89.50, "2026-12-01"));
        inventoryService.addItem(ItemFactory.createItem(
                ItemFactory.ItemType.FURNITURE, "F001", "Office Chair", 1, 1499.00, "Mesh"));
    }
}
