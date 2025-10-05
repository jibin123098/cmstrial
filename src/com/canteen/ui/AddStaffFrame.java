package com.canteen.ui;

import com.canteen.dao.UserDAO;
import com.canteen.model.Admin;
import com.canteen.model.Staff;
import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AddStaffFrame extends JFrame {

    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton saveBtn;
    private JButton cancelBtn;

    public AddStaffFrame() {
        setTitle("Add Staff Member");
        Dimension screenSize=Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width,screenSize.height);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(15);
        mainPanel.add(nameField, gbc);

        // Username
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(15);
        mainPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        mainPanel.add(passwordField, gbc);

        // Role (you can restrict to “STAFF”, etc.)
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        roleComboBox = new JComboBox<>(new String[]{"Staff", "Admin"});
        mainPanel.add(roleComboBox, gbc);

        // Buttons panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        saveBtn = new JButton("Save");
        cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(btnPanel, gbc);

        add(mainPanel);

        // Action listeners

        saveBtn.addActionListener((ActionEvent e) -> {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();

            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // You need a method in UserDAO to add user. E.g. UserDAO.createUser(...)

            User newUser;

            if ("ADMIN".equalsIgnoreCase(role)) {
                newUser = new Admin(0, name, username);  // ID will be auto-generated
            } else {
                newUser = new Staff(0, name, username);
            }

            newUser.setPassword(password); // ✅
            newUser.setRole(role.toUpperCase()); // ✅
            // ⚠️ Password field doesn't exist in model yet
            // if roles are uppercase in DB

            boolean success = UserDAO.addUser(newUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "Staff added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add staff (maybe username exists)", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> {
            this.dispose();
        });
    }
}
