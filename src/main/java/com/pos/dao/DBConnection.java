package com.pos.dao;

import java.sql.*;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:pos_database.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() {
        String createProducts = """
            CREATE TABLE IF NOT EXISTS products (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                name     TEXT    NOT NULL,
                category TEXT,
                price    REAL    NOT NULL,
                stock    INTEGER NOT NULL DEFAULT 0
            )
            """;

        String createSales = """
            CREATE TABLE IF NOT EXISTS sales (
                id             INTEGER PRIMARY KEY AUTOINCREMENT,
                total          REAL    NOT NULL,
                payment_method TEXT,
                date           TEXT    NOT NULL,
                item_count     INTEGER DEFAULT 0
            )
            """;

        String createSaleItems = """
            CREATE TABLE IF NOT EXISTS sale_items (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                sale_id     INTEGER NOT NULL,
                product_id  INTEGER NOT NULL,
                product_name TEXT,
                quantity    INTEGER NOT NULL,
                unit_price  REAL    NOT NULL,
                FOREIGN KEY (sale_id)    REFERENCES sales(id),
                FOREIGN KEY (product_id) REFERENCES products(id)
            )
            """;

        // Insert sample products on fresh DB
        String sampleProducts = """
            INSERT OR IGNORE INTO products (id, name, category, price, stock) VALUES
            (1, 'Pen',          'Stationery', 10.00,  100),
            (2, 'Notebook',     'Stationery', 55.00,   50),
            (3, 'Water Bottle', 'Accessories', 120.00, 30),
            (4, 'Eraser',       'Stationery', 5.00,   200),
            (5, 'Stapler',      'Office',     180.00,  20)
            """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createProducts);
            stmt.execute(createSales);
            stmt.execute(createSaleItems);
            stmt.execute(sampleProducts);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("DB initialization error: " + e.getMessage());
        }
    }
}
