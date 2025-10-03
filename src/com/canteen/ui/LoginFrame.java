package com.canteen.ui;

import com.canteen.dao.UserDAO;
import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {

    JTextField userField = new JTextField(15);
    JPasswordField passField = new JPasswordField(15);
    JButton loginBtn = new JButton("Login");

    private String expectedRole; // NEW

    public LoginFrame(String role) {
        this.expectedRole = role; // STORE ROLE

        setTitle("Login - " + role);
        setLayout(null);

        JLabel l1 = new JLabel("Username:");
        JLabel l2 = new JLabel("Password:");
        l1.setBounds(30, 30, 80, 25);
        l2.setBounds(30, 70, 80, 25);
        userField.setBounds(120, 30, 150, 25);
        passField.setBounds(120, 70, 150, 25);
        loginBtn.setBounds(120, 110, 100, 30);

        add(l1);
        add(l2);
        add(userField);
        add(passField);
        add(loginBtn);

        // 🔁 Back button
        JButton backBtn = new JButton("Back");
        backBtn.setBounds(120, 150, 70, 25);
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new UserSelectionFrame().setVisible(true);
        });


        loginBtn.addActionListener((ActionEvent e) -> {
            String uname = userField.getText().trim();
            String pwd = new String(passField.getPassword());

            User u = UserDAO.authenticate(uname, pwd);

            if (u == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
                return;
            }

            if (!u.getRole().equalsIgnoreCase(expectedRole)) {
                JOptionPane.showMessageDialog(this, "Access denied: not a " + expectedRole);
                return;
            }

            JOptionPane.showMessageDialog(this, "Welcome " + u.getName());
            dispose();

            switch (u.getRole()) {
                case "ADMIN":
                    new AdminFrame(u).setVisible(true);
                    break;
                case "STAFF":
                    new StaffFrame(u).setVisible(true);
                    break;
                default:
                    new CustomerFrame(u).setVisible(true);
                    break;
            }
        });

        Dimension screenSize=Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width,screenSize.height);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
}
