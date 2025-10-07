package com.canteen.ui;

import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {
    private User user;

    public AdminFrame(User u) {
        this.user = u;

        setTitle("Admin Dashboard - " + u.getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Set the frame size to full screen size (window size)
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);

        setLocationRelativeTo(null);

        // Use a nicer layout instead of null
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title or welcome label
        JLabel welcomeLabel = new JLabel("Welcome, " + u.getName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(welcomeLabel, gbc);

        gbc.gridwidth = 1;

        // Button definitions
        JButton reportBtn = new JButton("View Reports");
        JButton stockBtn = new JButton("Manage Stock");
        JButton menuBtn = new JButton("Add / Update Menu");
        JButton addStaffBtn = new JButton("Add Staff Member");  // NEW
        JButton backBtn = new JButton("Logout / Back");

        // Place buttons
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(reportBtn, gbc);
        gbc.gridx = 1;
        mainPanel.add(stockBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(menuBtn, gbc);
        gbc.gridx = 1;
        mainPanel.add(addStaffBtn, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(backBtn, gbc);

        // Wrap mainPanel in a container panel to center it
        JPanel container = new JPanel(new GridBagLayout());
        GridBagConstraints containerGbc = new GridBagConstraints();
        containerGbc.gridx = 0;
        containerGbc.gridy = 0;
        container.add(mainPanel, containerGbc);

        // Set container as content pane
        setContentPane(container);

        // Action listeners
        reportBtn.addActionListener(e -> {
            new ReportFrame().setVisible(true);
        });

        stockBtn.addActionListener(e -> {
            new StockManagerFrame().setVisible(true);
        });

        menuBtn.addActionListener(e -> {
            new MenuManagerFrame().setVisible(true);
        });

        addStaffBtn.addActionListener(e -> {
            // Open your staff-adding UI here
            new AddStaffFrame().setVisible(true);
        });

        backBtn.addActionListener(e -> {
            dispose();
            new UserSelectionFrame().setVisible(true);
        });
    }
}
