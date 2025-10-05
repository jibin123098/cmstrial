package com.canteen.ui;

import com.canteen.dao.OrderDAO;
import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class StaffFrame extends JFrame {
    private User user;
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> list = new JList<>(listModel);


    public StaffFrame(User u) {
        this.user = u;
        setTitle("Staff - " + u.getName());
        refreshList();
        JScrollPane sp = new JScrollPane(list);
        sp.setBounds(10,10,260,200);
        add(sp);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"PENDING", "COMPLETED"});
        statusBox.setBounds(10, 220, 150, 30);
        add(statusBox);

        JButton updateStatusBtn = new JButton("Update Status");
        updateStatusBtn.setBounds(10, 260, 150, 30);
        add(updateStatusBtn);


        // 🔁 Back Button
        JButton backBtn = new JButton("Back");
        backBtn.setBounds(180, 220, 90, 30); // Next to "Mark Completed"
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new UserSelectionFrame().setVisible(true);
        });

        updateStatusBtn.addActionListener((ActionEvent e) -> {
            String selected = list.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an order first");
                return;
            }

            String newStatus = (String) statusBox.getSelectedItem();

            try {
                int orderId = Integer.parseInt(selected.split("#")[1].split(" ")[0]);

                if (OrderDAO.updateOrderStatus(orderId, newStatus)) {
                    JOptionPane.showMessageDialog(this, "Order " + orderId + " updated to " + newStatus);
                    refreshList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update order status");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Could not parse order ID.");
            }
        });

        JButton showTodayOrdersBtn = new JButton("Today's Orders");
        showTodayOrdersBtn.setBounds(180, 260, 150, 30);
        add(showTodayOrdersBtn);

        showTodayOrdersBtn.addActionListener(e -> {
            List<String> todaysOrders = OrderDAO.getTodayOrders();
            if (todaysOrders.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No orders placed today.");
            } else {
                JTextArea area = new JTextArea();
                for (String order : todaysOrders) {
                    area.append(order + "\n\n");
                }
                area.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(area);
                scrollPane.setPreferredSize(new Dimension(500, 400));
                JOptionPane.showMessageDialog(this, scrollPane, "Today's Orders", JOptionPane.INFORMATION_MESSAGE);
            }
        });



        setLayout(null);
        Dimension screenSize=Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width,screenSize.height);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void refreshList() {
        listModel.clear();
        List<Integer> ids = OrderDAO.getPendingOrderIds();
        System.out.println("StaffFrame.refreshList(): pending IDs = " + ids);
        for (int id : ids) {
            String summary = OrderDAO.getOrderSummaryById(id);
            System.out.println("StaffFrame: summary for id " + id + " = " + summary);
            listModel.addElement(summary);
        }
    }

}



