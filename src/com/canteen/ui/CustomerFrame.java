package com.canteen.ui;

import com.canteen.dao.MenuItemDAO;
import com.canteen.dao.OrderDAO;
import com.canteen.model.MenuItem;
import com.canteen.model.OrderItem;
import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerFrame extends JFrame {
    private User user;
    private double unpaidTotal = 0.0;
    private List<Integer> sessionOrderIds = new ArrayList<>();
    private List<OrderItem> sessionOrderedItems = new ArrayList<>();
    private Integer currentOrderId = null;


    private JList<MenuItem> menuList;
    private DefaultListModel<MenuItem> listModel;
    private JTextField qtyField = new JTextField("1", 4);
    private JLabel unpaidLabel;

    private DefaultListModel<String> ordersModel = new DefaultListModel<>();
    private JList<String> ordersList = new JList<>(ordersModel);

    public CustomerFrame(User u) {
        this.user = u;

        setTitle("Customer - " + u.getName());
        setLayout(null);

        // 🔁 Back Button
        JButton backBtn = new JButton("Back");
        backBtn.setBounds(150, 385, 70, 25);
        add(backBtn);

        backBtn.addActionListener(e -> {
            if (unpaidTotal > 0) {
                JOptionPane.showMessageDialog(this, "⚠ You have unpaid orders. Please complete payment before leaving.");
                return;
            }
            // Hide the frame, but keep the session (do NOT dispose)
            this.setVisible(false);
            new UserSelectionFrame().setVisible(true);
        });

        // ----- MENU LIST -----
        listModel = new DefaultListModel<>();
        MenuItemDAO.getAll().forEach(listModel::addElement);
        menuList = new JList<>(listModel);
        JScrollPane sp = new JScrollPane(menuList);
        sp.setBounds(10, 10, 360, 200);

        // ----- ORDER CONTROLS -----
        JButton addBtn = new JButton("Place Order");
        addBtn.setBounds(10, 220, 120, 30);
        qtyField.setBounds(140, 220, 40, 30);

        JButton myOrdersBtn = new JButton("View My Orders");
        myOrdersBtn.setBounds(200, 220, 150, 30);

        JButton payNowBtn = new JButton("Pay Now");
        payNowBtn.setBounds(10, 380, 120, 30);
        add(payNowBtn);

        unpaidLabel = new JLabel("Unpaid Total: ₹0.00");
        unpaidLabel.setBounds(235, 380, 160, 30);
        add(unpaidLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(150, 420, 120, 30);

        // ----- ORDER HISTORY LIST -----
        JScrollPane orderScroll = new JScrollPane(ordersList);
        orderScroll.setBounds(10, 260, 360, 120);

        // Add components
        add(sp);
        add(addBtn);
        add(qtyField);
        add(myOrdersBtn);
        add(orderScroll);
        add(logoutBtn);

        // ===== ORDER BUTTON ACTION =====
        addBtn.addActionListener((ActionEvent e) -> {
            MenuItem sel = menuList.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(this, "Select an item");
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(qtyField.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity");
                return;
            }
            if (qty <= 0 || qty > sel.getStock()) {
                JOptionPane.showMessageDialog(this, "Invalid qty / insufficient stock");
                return;
            }

            List<OrderItem> items = new ArrayList<>();
            items.add(new OrderItem(sel.getId(), sel.getName(), qty, sel.getPrice()));
            System.out.println("Added item: " + sel.getName());

            // 1. Check if this is the first item in the order session
            if (currentOrderId == null) {
                // Create a new empty order and get its ID
                currentOrderId = OrderDAO.createEmptyOrder(user.getId(), 0.0);  // total will be updated later
                if (currentOrderId <= 0) {
                    JOptionPane.showMessageDialog(this, "Failed to start order.");
                    return;
                }
                sessionOrderIds.add(currentOrderId);  // store it in the list for display
            }

// 2. Add selected item to this order
            boolean added = OrderDAO.addItemToOrder(currentOrderId, sel.getId(), qty, sel.getPrice());

            if (added) {
                OrderItem newItem = new OrderItem(sel.getId(), sel.getName(), qty, sel.getPrice());
                sessionOrderedItems.add(newItem);

                double totalPrice = qty * sel.getPrice();
                unpaidTotal += totalPrice;

                // 3. Update the total in the database
                OrderDAO.updateOrderTotal(currentOrderId, unpaidTotal);

                updateUnpaidLabel();

                JOptionPane.showMessageDialog(this, "Item added to Order #" + currentOrderId + "\nAmount: ₹" + totalPrice);
                refreshMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add item.");
            }


        });

        // ===== VIEW ORDERS =====
        myOrdersBtn.addActionListener((ActionEvent e) -> {
            ordersModel.clear();
            if (sessionOrderIds.isEmpty()) {
                ordersModel.addElement("No orders placed in this session.");
                return;
            }
            for (int orderId : sessionOrderIds) {
                String orderDetails = OrderDAO.getOrderSummaryById(orderId);
                ordersModel.addElement(orderDetails);
            }
        });

        // ===== PAY NOW ACTION =====
        payNowBtn.addActionListener(e -> {
            if (unpaidTotal == 0) {
                JOptionPane.showMessageDialog(this, "No pending amount to pay.");
            } else {
                this.setVisible(false);
                new PaymentFrame(user, unpaidTotal, this, sessionOrderIds, sessionOrderedItems);
            }
        });

        logoutBtn.addActionListener(e -> {
            if (unpaidTotal > 0) {
                JOptionPane.showMessageDialog(this,
                        "⚠ You have unpaid orders. Please complete payment before logging out.");
                return;
            }
            sessionOrderIds.clear();
            sessionOrderedItems.clear();
            currentOrderId = null;

            dispose();  // Close this frame
            new UserSelectionFrame().setVisible(true);  // Go back to user selection
        });

        // ===== PREVENT CLOSE IF UNPAID =====
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (unpaidTotal > 0) {
                    JOptionPane.showMessageDialog(CustomerFrame.this,
                            "⚠ You have unpaid orders. Please pay before exiting.");
                } else {
                    dispose();
                }
            }
        });

        // Final setup
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    private int createNewOrder(double total) {
        return OrderDAO.createEmptyOrder(user.getId(), total); // we'll write this method
    }


    public void clearUnpaidTotal() {
        unpaidTotal = 0.0;
        currentOrderId=null;
        updateUnpaidLabel();
    }

    private void updateUnpaidLabel() {
        unpaidLabel.setText("Unpaid Total: ₹" + String.format("%.2f", unpaidTotal));
    }

    private void refreshMenu() {
        listModel.clear();
        MenuItemDAO.getAll().forEach(listModel::addElement);
    }

    public List<OrderItem> getUnpaidOrderItems() {
        return new ArrayList<>(sessionOrderedItems);
    }

}
