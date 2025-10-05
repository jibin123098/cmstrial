package com.canteen.dao;

import com.canteen.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public static String getDailySalesSummary() {
        String sql = "SELECT COUNT(*) AS total_orders, SUM(total) AS total_sales FROM orders WHERE DATE(created_at) = CURDATE()";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int totalOrders = rs.getInt("total_orders");
                double totalSales = rs.getDouble("total_sales");
                return "Total Orders: " + totalOrders + "\nTotal Sales: ₹" + totalSales;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "No data for today.";
    }

    public static List<String> getTodayOrderSummaries() {
        List<String> orders = new ArrayList<>();
        String sql = "SELECT id, total, order_status, payment_status FROM orders WHERE DATE(created_at) = CURDATE() ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                double total = rs.getDouble("total");
                String orderStatus = rs.getString("order_status");
                String paymentStatus = rs.getString("payment_status");

                String orderSummary = "Order #" + id + " | ₹" + total + " | Status: " + orderStatus + " | Payment: " + paymentStatus;
                orders.add(orderSummary);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }
}
