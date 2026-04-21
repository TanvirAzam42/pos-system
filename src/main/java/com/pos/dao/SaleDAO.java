package com.pos.dao;

import com.pos.model.CartItem;
import com.pos.model.Sale;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SaleDAO {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public int saveSale(List<CartItem> items, double total, String paymentMethod) {
        String saleSql = "INSERT INTO sales (total, payment_method, date, item_count) VALUES (?, ?, ?, ?)";
        String itemSql = "INSERT INTO sale_items (sale_id, product_id, product_name, quantity, unit_price) VALUES (?, ?, ?, ?, ?)";
        int saleId = -1;

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false); // transaction

            // Insert sale record
            try (PreparedStatement ps = c.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDouble(1, total);
                ps.setString(2, paymentMethod);
                ps.setString(3, LocalDateTime.now().format(FMT));
                ps.setInt(4, items.stream().mapToInt(CartItem::getQuantity).sum());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) saleId = keys.getInt(1);
            }

            // Insert each sale item
            if (saleId > 0) {
                try (PreparedStatement ps = c.prepareStatement(itemSql)) {
                    for (CartItem item : items) {
                        ps.setInt(1, saleId);
                        ps.setInt(2, item.getProduct().getId());
                        ps.setString(3, item.getProduct().getName());
                        ps.setInt(4, item.getQuantity());
                        ps.setDouble(5, item.getProduct().getPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }

            c.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return saleId;
    }

    public List<Sale> getAll() {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Sale> getByDateRange(String from, String to) {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE date BETWEEN ? AND ? ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getTotalSalesCount() {
        String sql = "SELECT COUNT(*) FROM sales";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public Map<String, Double> getRevenueByCategory() {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = """
            SELECT p.category, SUM(si.quantity * si.unit_price) as revenue
            FROM sale_items si
            JOIN products p ON si.product_id = p.id
            GROUP BY p.category
            ORDER BY revenue DESC
            """;
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                map.put(rs.getString("category"), rs.getDouble("revenue"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    public Map<String, Double> getDailySalesLast7Days() {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = """
            SELECT DATE(date) as day, SUM(total) as revenue
            FROM sales
            WHERE date >= DATE('now', '-6 days')
            GROUP BY day
            ORDER BY day
            """;
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next())
                map.put(rs.getString("day"), rs.getDouble("revenue"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    private Sale mapRow(ResultSet rs) throws SQLException {
        return new Sale(
            rs.getInt("id"),
            rs.getDouble("total"),
            rs.getString("payment_method"),
            rs.getString("date"),
            rs.getInt("item_count")
        );
    }
}
