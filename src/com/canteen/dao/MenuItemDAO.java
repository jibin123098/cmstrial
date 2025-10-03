package com.canteen.dao;

import com.canteen.db.DBConnection;
import com.canteen.model.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDAO {
    public static List<MenuItem> getAll() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT id,name,price,stock FROM menu_items";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MenuItem(rs.getInt("id"), rs.getString("name"),
                        rs.getDouble("price"), rs.getInt("stock")));
            }
        } catch (Exception e){ e.printStackTrace(); }
        return list;
    }

    public static MenuItem findById(int id) {
        String sql = "SELECT id,name,price,stock FROM menu_items WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) return new MenuItem(id, rs.getString("name"), rs.getDouble("price"), rs.getInt("stock"));
            }
        } catch (Exception e){ e.printStackTrace(); }
        return null;
    }

    public static boolean updateStock(int id, int newStock) {
        String sql = "UPDATE menu_items SET stock=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e){ e.printStackTrace(); return false;}
    }
}
