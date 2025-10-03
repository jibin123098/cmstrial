package com.canteen.ui;

import com.canteen.ui.LoginFrame;
import com.canteen.model.User;
import com.canteen.ui.CustomerFrame;
import com.canteen.model.GuestCustomer;
import com.canteen.dao.UserDAO;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UserSelectionFrame extends JFrame implements ActionListener {

    JButton customerButton;
    JButton staffButton;
    JButton adminButton;
    JPanel buttonPanel;
    JLabel label1;
    JLabel label2;

    public UserSelectionFrame() {
        setTitle("User Selection");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Title label
        label2 = new JLabel("Canteen Management System");
        label2.setFont(new Font("Comic Sans MS", Font.BOLD, 25));
        label2.setHorizontalAlignment(JLabel.CENTER);
        add(label2, BorderLayout.NORTH);

        // Panel for buttons and label
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        label1 = new JLabel("Select your role:");
        label1.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        label1.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Buttons
        customerButton = new JButton("CUSTOMER");
        staffButton = new JButton("STAFF");
        adminButton = new JButton("ADMIN");

        customerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        staffButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add action listeners
        customerButton.addActionListener(this);
        staffButton.addActionListener(this);
        adminButton.addActionListener(this);

        // Add components with spacing
        buttonPanel.add(Box.createVerticalGlue());
        buttonPanel.add(label1);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        buttonPanel.add(customerButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        buttonPanel.add(staffButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        buttonPanel.add(adminButton);
        buttonPanel.add(Box.createVerticalGlue());

        add(buttonPanel, BorderLayout.CENTER);
        Dimension screenSize=Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width,screenSize.height);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == customerButton) {
            // Skip login and open CustomerFrame directly
            User guestCustomer = UserDAO.getOrCreateGuestUser();
            if (guestCustomer != null) {
                new CustomerFrame(guestCustomer).setVisible(true);
                dispose(); // close selection window
            } else {
                JOptionPane.showMessageDialog(this, "Failed to load guest user.");
            }



        } else if (e.getSource() == staffButton) {
            new LoginFrame("STAFF").setVisible(true);
        } else if (e.getSource() == adminButton) {
            new LoginFrame("ADMIN").setVisible(true);
        }
        this.dispose(); // Close the selection window
    }
}
