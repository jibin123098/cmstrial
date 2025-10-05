package com.canteen.dao;

import com.canteen.db.DBConnection;
import com.canteen.model.StockItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

    public static List<StockItem> getAllStockItems() {
        List<StockItem> list = new ArrayList<>();
        String sql = "SELECT id, name, quantity FROM stock_items";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new StockItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public static boolean addOrUpdateStockItem(String name, int quantity) {
        String checkSql = "SELECT id FROM stock_items WHERE name = ?";
        String updateSql = "UPDATE stock_items SET quantity = ? WHERE id = ?";
        String insertSql = "INSERT INTO stock_items (name, quantity) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement check = c.prepareStatement(checkSql)) {

            check.setString(1, name);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                try (PreparedStatement update = c.prepareStatement(updateSql)) {
                    update.setInt(1, quantity);
                    update.setInt(2, id);
                    return update.executeUpdate() > 0;
                }
            } else {
                try (PreparedStatement insert = c.prepareStatement(insertSql)) {
                    insert.setString(1, name);
                    insert.setInt(2, quantity);
                    return insert.executeUpdate() > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
