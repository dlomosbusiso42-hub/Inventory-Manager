package com.thabiso.inventory.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles JDBC connection setup and schema creation.
 * Reads credentials from environment variables so nothing sensitive
 * is hardcoded or committed to the repo.
 *
 * Required env vars:
 *   DB_URL      e.g. jdbc:mysql://localhost:3306/inventory_db
 *   DB_USER     e.g. root
 *   DB_PASSWORD e.g. your_password
 */
public class DatabaseConnection {

    private static final String DB_URL = System.getenv().getOrDefault(
            "DB_URL", "jdbc:mysql://localhost:3306/inventory_db");
    private static final String DB_USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Creates the items table if it doesn't already exist.
     * Called once on startup so the app works on a fresh database.
     */
    public static void initSchema() {
        String sql = """
                CREATE TABLE IF NOT EXISTS items (
                    id VARCHAR(20) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    category VARCHAR(30) NOT NULL,
                    quantity INT NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    extra_attribute VARCHAR(100)
                )
                """;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Warning: could not initialise database (running in memory-only mode). " + e.getMessage());
        }
    }
}
