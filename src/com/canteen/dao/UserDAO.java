package com.canteen.dao;

import com.canteen.db.DBConnection;
import com.canteen.model.Admin;
import com.canteen.model.Customer;
import com.canteen.model.Staff;
import com.canteen.model.User;
import com.canteen.model.GuestCustomer;

import java.sql.*;

public class UserDAO {
    private static GuestCustomer guestUserSession = null;

    public static User authenticate(String username, String password) {
        String sql = "SELECT id,name,username,role FROM users WHERE username=? AND password=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String role = rs.getString("role");
                    switch (role) {
                        case "ADMIN": return new Admin(id, name, username);
                        case "STAFF": return new Staff(id, name, username);
                        default: return new Customer(id, name, username);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static User getOrCreateGuestUser() {
        if (guestUserSession != null) {
            return guestUserSession;
        }
        try (Connection conn = DBConnection.getConnection()) {
            String selectQuery = "SELECT * FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(selectQuery);
            ps.setString(1, "guest");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                return new GuestCustomer(id);
            }

            String insertQuery = "INSERT INTO users (name, username, role) VALUES (?, ?, ?)";
            PreparedStatement insertPs = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
            insertPs.setString(1, "Guest");
            insertPs.setString(2, "guest");
            insertPs.setString(3, "CUSTOMER");
            insertPs.executeUpdate();

            ResultSet keys = insertPs.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                return new GuestCustomer(id);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void clearGuestUserSession() {
        guestUserSession = null;
    }

    // ✅ NEW METHOD: Add a user (staff/admin)
    public static boolean addUser(User user) {
        String sql = "INSERT INTO users (name, username, password, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole().toUpperCase());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLIntegrityConstraintViolationException dup) {
            // Username already exists
            System.err.println("Username already exists: " + user.getUsername());
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
