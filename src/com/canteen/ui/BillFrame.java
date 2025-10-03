package com.canteen.ui;

import com.canteen.model.MenuItem;
import com.canteen.model.OrderItem;
import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;



public class BillFrame extends JFrame {

    public BillFrame(User user, List<OrderItem> orderItems, double totalAmount, double paidAmount,CustomerFrame customerFrame) {
        System.out.println("=== BILL FRAME DATA ===");
        for (OrderItem item : orderItems) {
            System.out.println(item.getMenuItemName() + " x" + item.getQuantity() + " - ₹" + item.getPrice());
        }


        setTitle("Bill Receipt - " + user.getName());
        setLayout(null);


        JLabel heading = new JLabel("🧾 Canteen Bill Receipt", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setBounds(100, 10, 400, 30);
        add(heading);

        JTextArea billArea = new JTextArea();
        billArea.setEditable(false);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        StringBuilder bill = new StringBuilder();
        bill.append("Customer: ").append(user.getName()).append("\n");
        bill.append("--------------------------------------------------\n");
        bill.append(String.format("%-20s %-10s %-10s\n", "Item", "Qty", "Price"));
        bill.append("--------------------------------------------------\n");

        for (OrderItem item : orderItems) {
            System.out.println("📦 Bill item: " + item.getMenuItemName() + " x" + item.getQuantity()+" "+item.getPrice());
            bill.append(String.format("%-20s %-10d ₹%-10.2f\n",
                    item.getMenuItemName(), item.getQuantity(), item.getPrice()));
        }

        bill.append("--------------------------------------------------\n");
        bill.append(String.format("Total: ₹%.2f\n", totalAmount));
        bill.append(String.format("Paid: ₹%.2f\n", paidAmount));
        bill.append(String.format("Change: ₹%.2f\n", (paidAmount - totalAmount)));
        bill.append("Status: PAID ✅\n");
        bill.append("--------------------------------------------------\n");
        bill.append("Thank you! Visit again.\n");

        billArea.setText(bill.toString());

        JScrollPane scrollPane = new JScrollPane(billArea);
        scrollPane.setBounds(100, 50, 400, 300);
        add(scrollPane);

        JButton backBtn = new JButton("Back to Menu");
        backBtn.setBounds(230, 370, 140, 30);
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose(); // Close bill window
            customerFrame.setVisible(true); // show existing frame
        });


        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width, screenSize.height);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);
    }
}
