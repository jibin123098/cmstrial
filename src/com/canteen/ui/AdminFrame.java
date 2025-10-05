package com.canteen.ui;

import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {
    private User user;

    public AdminFrame(User u) {
        this.user = u;

        setTitle("Admin Dashboard - " + u.getName());
        setLayout(null);

        JButton reportBtn = new JButton("View Reports");
        JButton stockBtn = new JButton("Manage Stock");
        JButton menuBtn = new JButton("Add/Update Menu");
        JButton backBtn = new JButton("Back");

        reportBtn.setBounds(50, 50, 200, 40);
        stockBtn.setBounds(50, 110, 200, 40);
        menuBtn.setBounds(50, 170, 200, 40);
        backBtn.setBounds(50, 230, 200, 40);

        add(reportBtn);
        add(stockBtn);
        add(menuBtn);
        add(backBtn);

        reportBtn.addActionListener(e -> new ReportFrame().setVisible(true));
        stockBtn.addActionListener(e -> new StockManagerFrame().setVisible(true));
        menuBtn.addActionListener(e -> new MenuManagerFrame().setVisible(true));
        backBtn.addActionListener(e -> {
            dispose();
            new UserSelectionFrame().setVisible(true);
        });

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
}
