package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.dao.UserDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class UserSelectionFrame extends JFrame implements ActionListener {

    JButton customerButton;
    JButton staffButton;
    JButton adminButton;
    JPanel buttonPanel;
    JLabel label1;
    JLabel label2;

    private Image backgroundImage;

    public UserSelectionFrame() {
        setTitle("User Selection");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Load background image
        try {
            backgroundImage = ImageIO.read(new File("img.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Background image not found.");
        }

        // Set custom content pane with background image
        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        // Title label (top center)
        label2 = new JLabel("Canteen Management System");
        label2.setFont(new Font("Comic Sans MS", Font.BOLD, 40)); // bigger font
        label2.setHorizontalAlignment(JLabel.CENTER);
        label2.setForeground(Color.WHITE);
        backgroundPanel.add(label2, BorderLayout.NORTH);

        // Panel for buttons and label, vertical BoxLayout
        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        label1 = new JLabel("Select your role:");
        label1.setFont(new Font("Comic Sans MS", Font.BOLD, 28)); // bigger font
        label1.setAlignmentX(Component.CENTER_ALIGNMENT);
        label1.setForeground(Color.WHITE);

        // Buttons
        customerButton = new JButton("CUSTOMER");
        staffButton = new JButton("STAFF");
        adminButton = new JButton("ADMIN");

        // Make buttons bigger
        Dimension buttonSize = new Dimension(300, 70);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 28);

        JButton[] buttons = {customerButton, staffButton, adminButton};
        for (JButton btn : buttons) {
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setPreferredSize(buttonSize);
            btn.setMaximumSize(buttonSize);
            btn.setFont(buttonFont);
        }

        // Add action listeners
        customerButton.addActionListener(this);
        staffButton.addActionListener(this);
        adminButton.addActionListener(this);

        // Add components with vertical glue for vertical centering
        buttonPanel.add(Box.createVerticalGlue());
        buttonPanel.add(label1);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        buttonPanel.add(customerButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(staffButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(adminButton);
        buttonPanel.add(Box.createVerticalGlue());

        // Wrapper panel to place buttonPanel on left half, vertically centered
        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.setOpaque(false);

        // Add horizontal glue to left and right of buttonPanel to push it center-left
        JPanel horizontalCenterPanel = new JPanel();
        horizontalCenterPanel.setOpaque(false);
        horizontalCenterPanel.setLayout(new BoxLayout(horizontalCenterPanel, BoxLayout.X_AXIS));

        horizontalCenterPanel.add(Box.createHorizontalGlue());
        horizontalCenterPanel.add(buttonPanel);
        horizontalCenterPanel.add(Box.createHorizontalGlue());

        leftWrapper.add(horizontalCenterPanel, BorderLayout.CENTER);

        // Add leftWrapper to the left half of the frame using JSplitPane or just BorderLayout.WEST with fixed size
        // Let's use a JPanel with fixed preferred size equal to half screen width
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int halfWidth = screenSize.width / 2;
        leftWrapper.setPreferredSize(new Dimension(halfWidth, screenSize.height));

        backgroundPanel.add(leftWrapper, BorderLayout.WEST);

        setSize(screenSize.width, screenSize.height);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == customerButton) {
            User guestCustomer = UserDAO.getOrCreateGuestUser();
            if (guestCustomer != null) {
                new CustomerFrame(guestCustomer).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to load guest user.");
            }
        } else if (e.getSource() == staffButton) {
            new LoginFrame("STAFF").setVisible(true);
            dispose();
        } else if (e.getSource() == adminButton) {
            new LoginFrame("ADMIN").setVisible(true);
            dispose();
        }
    }

    private class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}
