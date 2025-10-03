package com.canteen.ui;

import com.canteen.dao.MenuItemDAO;
import com.canteen.dao.OrderDAO;
import com.canteen.model.MenuItem;
import com.canteen.model.OrderItem;
import com.canteen.model.User;
import com.canteen.ui.CustomerFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class PaymentFrame extends JFrame {
    private List<OrderItem> unpaidOrderItems;
    private CustomerFrame parentFrame;
    private List<Integer> orderIds;
    private double totalAmount;

    public PaymentFrame(User user, double totalAmount, CustomerFrame parentFrame, List<Integer> orderIds, List<OrderItem> itemsOrdered) {
        setTitle("Payment - " + user.getName());
        setLayout(null);

        this.unpaidOrderItems = itemsOrdered;
        this.orderIds = orderIds;
        this.totalAmount = totalAmount;
        this.parentFrame = parentFrame;


        JLabel totalLabel = new JLabel("Total Amount: ₹" + totalAmount);
        totalLabel.setBounds(50, 30, 300, 30);
        add(totalLabel);

        JLabel enterLabel = new JLabel("Enter Amount Paid:");
        enterLabel.setBounds(50, 80, 150, 30);
        add(enterLabel);

        JTextField paidField = new JTextField();
        paidField.setBounds(200, 80, 100, 30);
        add(paidField);

        JButton payBtn = new JButton("Pay");
        payBtn.setBounds(50, 130, 100, 30);
        add(payBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(170, 130, 100, 30);
        add(backBtn);

        payBtn.addActionListener((ActionEvent e) -> {
            try {
                double paid = Double.parseDouble(paidField.getText());
                if (paid < totalAmount) {
                    JOptionPane.showMessageDialog(this, "Insufficient amount paid.");
                } else {
                    // ✅ Update stock now
                    for (OrderItem item : unpaidOrderItems) {
                            System.out.println("📦 Bill item: " + item.getMenuItemName() + " x" + item.getQuantity()+" "+item.getPrice());

                        MenuItem original = MenuItemDAO.findById(item.getMenuItemId());
                        if (original != null) {
                            int updatedStock = original.getStock() - item.getQuantity();
                            MenuItemDAO.updateStock(original.getId(), updatedStock);
                        }
                    }


                    // ✅ Update order status to PAID
                    for (int id : orderIds) {
                        OrderDAO.updatePaymentStatus(id, "PAID");
                    }

                    JOptionPane.showMessageDialog(this, "✅ Payment successful!\nChange: ₹" + (paid - totalAmount));

// Clear unpaid state
                    parentFrame.clearUnpaidTotal();

// Show Bill Frame
                    new BillFrame(user, unpaidOrderItems, totalAmount, paid,parentFrame).setVisible(true);



                    dispose(); // Close payment window

                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            }
        });

        backBtn.addActionListener(e -> {
            dispose();
            parentFrame.setVisible(true);
        });

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
