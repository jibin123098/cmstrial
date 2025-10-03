package com.canteen.dao;

import com.canteen.db.DBConnection;
import com.canteen.model.Admin;
import com.canteen.model.Customer;
import com.canteen.model.Staff;
import com.canteen.model.User;
import com.canteen.model.GuestCustomer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class UserDAO {
    private static GuestCustomer guestUserSession=null;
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
        if(guestUserSession!=null){
            return guestUserSession;
        }
        try (Connection conn = DBConnection.getConnection()) {
            // Try to find existing guest user
            String selectQuery = "SELECT * FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(selectQuery);
            ps.setString(1, "guest");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                return new GuestCustomer(id); // return existing guest user
            }

            // If not found, insert new guest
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
}
