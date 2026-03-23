package com.gamevault.dataLayer;

import com.gamevault.models.Order;
import com.gamevault.models.OrderItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    public int createOrder(Order order) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Orders (userId, status, total) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, order.getUserId());
                ps.setString(2, order.getStatus());
                ps.setDouble(3, order.calculateTotal());
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                int orderId = keys.next() ? keys.getInt(1) : -1;
                if (orderId == -1) { conn.rollback(); return -1; }

                PreparedStatement itemPs = conn.prepareStatement(
                    "INSERT INTO OrderItems (orderId, productId, productName, unitPrice, quantity) VALUES (?, ?, ?, ?, ?)");

                for (OrderItem item : order.getItems()) {
                    itemPs.setInt(1, orderId);
                    itemPs.setInt(2, item.getProductId());
                    itemPs.setString(3, item.getProductName());
                    itemPs.setDouble(4, item.getUnitPrice());
                    itemPs.setInt(5, item.getQuantity());
                    itemPs.executeUpdate();
                }

                conn.commit();
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM Orders WHERE userId = ? ORDER BY createdAt DESC")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Order o = mapOrder(rs);
                o.setItems(getItemsByOrderId(conn, o.getId()));
                orders.add(o);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    public List<Order> getAll() {
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                "SELECT * FROM Orders ORDER BY createdAt DESC")) {
            while (rs.next()) {
                Order o = mapOrder(rs);
                o.setItems(getItemsByOrderId(conn, o.getId()));
                orders.add(o);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    public int getTotalOrderCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Orders WHERE status='COMPLETED'")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    public double getTotalRevenue() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT SUM(total) FROM Orders WHERE status='COMPLETED'")) {
            return rs.getDouble(1);
        } catch (SQLException e) { return 0; }
    }

    private List<OrderItem> getItemsByOrderId(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM OrderItems WHERE orderId = ?");
        ps.setInt(1, orderId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            OrderItem item = new OrderItem();
            item.setId(rs.getInt("id"));
            item.setOrderId(rs.getInt("orderId"));
            item.setProductId(rs.getInt("productId"));
            item.setProductName(rs.getString("productName"));
            item.setUnitPrice(rs.getDouble("unitPrice"));
            item.setQuantity(rs.getInt("quantity"));
            items.add(item);
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setUserId(rs.getInt("userId"));
        o.setStatus(rs.getString("status"));
        o.setTotal(rs.getDouble("total"));
        o.setCreatedAt(rs.getString("createdAt"));
        return o;
    }
}
