package com.canteen.ui;

import com.canteen.dao.StockDAO;
import com.canteen.model.StockItem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class StockManagerFrame extends JFrame {
    private DefaultListModel<StockItem> stockModel = new DefaultListModel<>();
    private JList<StockItem> stockList = new JList<>(stockModel);
    private JTextField nameField = new JTextField();
    private JTextField qtyField = new JTextField();

    public StockManagerFrame() {
        setTitle("Manage Stock");
        setLayout(null);

        JScrollPane scrollPane = new JScrollPane(stockList);
        scrollPane.setBounds(20, 20, 350, 200);
        add(scrollPane);

        JLabel nameLabel = new JLabel("Item Name:");
        nameLabel.setBounds(20, 230, 100, 25);
        add(nameLabel);
        nameField.setBounds(120, 230, 150, 25);
        add(nameField);

        JLabel qtyLabel = new JLabel("Quantity:");
        qtyLabel.setBounds(20, 270, 100, 25);
        add(qtyLabel);
        qtyField.setBounds(120, 270, 150, 25);
        add(qtyField);

        JButton addBtn = new JButton("Add/Update Stock");
        addBtn.setBounds(120, 310, 150, 30);
        add(addBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(20, 360, 100, 30);
        add(backBtn);

        addBtn.addActionListener((ActionEvent e) -> {
            String name = nameField.getText().trim();
            int qty;

            try {
                qty = Integer.parseInt(qtyField.getText().trim());
                if (qty < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity");
                return;
            }

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty");
                return;
            }

            boolean success = StockDAO.addOrUpdateStockItem(name, qty);
            if (success) {
                JOptionPane.showMessageDialog(this, "Stock updated");
                refreshStockList();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update stock");
            }
        });

        backBtn.addActionListener(e -> dispose());

        refreshStockList();
        setSize(420, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void refreshStockList() {
        stockModel.clear();
        List<StockItem> items = StockDAO.getAllStockItems();
        items.forEach(stockModel::addElement);
    }
}
