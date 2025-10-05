package com.canteen.dao;

import com.canteen.db.DBConnection;
import com.canteen.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    public static int createEmptyOrder(int userId, double total) {
        String insOrder = "INSERT INTO orders (user_id, total, order_status, payment_status) VALUES (?, ?, 'PENDING','UNPAID')";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(insOrder, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setDouble(2, total);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
    public static boolean addItemToOrder(int orderId, int menuItemId, int qty, double price) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, menuItemId);
            ps.setInt(3, qty);
            ps.setDouble(4, price);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateOrderTotal(int orderId, double newTotal) {
        String sql = "UPDATE orders SET total = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, newTotal);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static int placeOrder(int userId, List<OrderItem> items, double total) {
        String insOrder = "INSERT INTO orders (user_id,total,status) VALUES (?,?, 'PENDING')";
        String insItem = "INSERT INTO order_items (order_id,menu_item_id,quantity,price) VALUES (?,?,?,?)";
        Connection c = null;
        try {
            c = DBConnection.getConnection();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(insOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setDouble(2, total);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    int orderId = keys.getInt(1);
                    try (PreparedStatement pis = c.prepareStatement(insItem)) {
                        for (OrderItem it : items) {
                            pis.setInt(1, orderId);
                            pis.setInt(2, it.getMenuItemId());
                            pis.setInt(3, it.getQuantity());
                            pis.setDouble(4, it.getPrice());
                            pis.addBatch();
                        }
                        pis.executeBatch();
                    }
                    // optionally add to sales_reports after completion
                    c.commit();
                    return orderId;
                }
            }
            c.rollback();
        } catch (Exception ex) {
            ex.printStackTrace();
            try { if (c!=null) c.rollback(); } catch (SQLException ignored){}
        } finally {
            try { if (c!=null) c.setAutoCommit(true); c.close(); } catch (Exception ignore){}
        }
        return -1;
    }
    public static List<String> getOrdersForCustomer(int userId) {
        List<String> orders = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM orders WHERE user_id = ? ORDER BY id DESC")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String status = rs.getString("status");
                double total = rs.getDouble("total");
                orders.add("Order #" + id + " | ₹" + total + " | " + status);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }



    public static List<Integer> getPendingOrderIds() {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM orders WHERE order_status='PENDING' ORDER BY id DESC";
        System.out.println("OrderDAO.getPendingOrderIds: executing SQL: " + sql);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                System.out.println("OrderDAO: found pending id = " + id);
                ids.add(id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ids;
    }



    public static boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET order_status=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e){ e.printStackTrace(); return false; }
    }

    public static boolean updatePaymentStatus(int orderId, String status) {
        String sql = "UPDATE orders SET payment_status = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<String> getTodayOrders() {
        List<String> orders = new ArrayList<>();
        String sql = "SELECT id, user_id, total, order_status, payment_status, created_at FROM orders WHERE DATE(created_at) = CURDATE() ORDER BY id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                int userId = rs.getInt("user_id");
                double total = rs.getDouble("total");
                String orderStatus = rs.getString("order_status");
                String paymentStatus = rs.getString("payment_status");
                Timestamp created = rs.getTimestamp("created_at");

                String summary = String.format("Order #%d | User: %d | ₹%.2f | %s | %s | %s",
                        id, userId, total, orderStatus, paymentStatus, created.toString());
                orders.add(summary);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }



    public static String getOrderSummaryById(int orderId) {
        System.out.println("OrderDAO.getOrderSummaryById called for id = " + orderId);

        StringBuilder summary = new StringBuilder();
        try (Connection c = DBConnection.getConnection()) {
            String orderSql = "SELECT total, order_status, payment_status FROM orders WHERE id = ?";
            try (PreparedStatement ps = c.prepareStatement(orderSql)) {
                ps.setInt(1, orderId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    double total = rs.getDouble("total");
                    String ostat = rs.getString("order_status");
                    String pstat = rs.getString("payment_status");
                    summary.append("Order #").append(orderId)
                            .append(" | ₹").append(total)
                            .append(" | Order: ").append(ostat)
                            .append(" | Payment: ").append(pstat)
                            .append("\n Items:\n");
                    System.out.println(" → total = " + total + ", order_status = " + ostat + ", payment_status = " + pstat);

                } else {
                    return "Order #" + orderId + " | Not found";
                }
            }

            String itemsSql = "SELECT oi.quantity, mi.name FROM order_items oi " +
                    "JOIN menu_items mi ON oi.menu_item_id = mi.id " +
                    "WHERE oi.order_id = ?";
            try (PreparedStatement itemStmt = c.prepareStatement(itemsSql)) {
                itemStmt.setInt(1, orderId);
                ResultSet itemRs = itemStmt.executeQuery();
                while (itemRs.next()) {
                    int qty = itemRs.getInt("quantity");
                    String name = itemRs.getString("name");
                    summary.append(" - ").append(name).append(" x").append(qty).append("\n");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Order #" + orderId + " | Error loading details";
        }
        return summary.toString();
    }
}
