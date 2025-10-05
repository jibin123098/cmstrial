package com.canteen.ui;

import com.canteen.dao.MenuItemDAO;
import com.canteen.model.MenuItem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MenuManagerFrame extends JFrame {
    private DefaultListModel<MenuItem> menuModel = new DefaultListModel<>();
    private JList<MenuItem> menuList = new JList<>(menuModel);

    private JTextField nameField = new JTextField();
    private JTextField priceField = new JTextField();
    private JTextField stockField = new JTextField();

    public MenuManagerFrame() {
        setTitle("Manage Menu Items");
        setLayout(null);

        JScrollPane scrollPane = new JScrollPane(menuList);
        scrollPane.setBounds(20, 20, 360, 200);
        add(scrollPane);

        JLabel nameLabel = new JLabel("Name:");
        JLabel priceLabel = new JLabel("Price:");
        JLabel stockLabel = new JLabel("Stock:");

        nameLabel.setBounds(20, 230, 100, 25);
        priceLabel.setBounds(20, 270, 100, 25);
        stockLabel.setBounds(20, 310, 100, 25);

        nameField.setBounds(120, 230, 180, 25);
        priceField.setBounds(120, 270, 180, 25);
        stockField.setBounds(120, 310, 180, 25);

        add(nameLabel);
        add(priceLabel);
        add(stockLabel);

        add(nameField);
        add(priceField);
        add(stockField);

        JButton addBtn = new JButton("Add Item");
        JButton updateBtn = new JButton("Update Selected");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton backBtn = new JButton("Back");

        addBtn.setBounds(320, 230, 130, 25);
        updateBtn.setBounds(320, 270, 130, 25);
        deleteBtn.setBounds(320, 310, 130, 25);
        backBtn.setBounds(20, 360, 100, 30);

        add(addBtn);
        add(updateBtn);
        add(deleteBtn);
        add(backBtn);

        refreshMenuList();

        addBtn.addActionListener((ActionEvent e) -> {
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String stockText = stockField.getText().trim();

            try {
                double price = Double.parseDouble(priceText);
                int stock = Integer.parseInt(stockText);
                if (name.isEmpty() || stock < 0) throw new IllegalArgumentException();

                boolean success = MenuItemDAO.addMenuItem(name, price, stock);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Item added");
                    refreshMenuList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add item");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input");
            }
        });

        updateBtn.addActionListener((ActionEvent e) -> {
            MenuItem selected = menuList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an item to update");
                return;
            }

            try {
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());
                if (name.isEmpty() || stock < 0) throw new IllegalArgumentException();

                // Update fields on selected MenuItem
                selected.setName(name);
                selected.setPrice(price);
                selected.setStock(stock);

                boolean success = MenuItemDAO.updateMenuItem(selected);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Item updated");
                    refreshMenuList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update item");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input");
            }
        });

        deleteBtn.addActionListener((ActionEvent e) -> {
            MenuItem selected = menuList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an item to delete");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete " + selected.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = MenuItemDAO.deleteMenuItem(selected.getId());
                if (success) {
                    JOptionPane.showMessageDialog(this, "Item deleted");
                    refreshMenuList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete item");
                }
            }
        });

        backBtn.addActionListener(e -> dispose());

        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void refreshMenuList() {
        menuModel.clear();
        for (MenuItem item : MenuItemDAO.getAll()) {
            menuModel.addElement(item);
        }
    }
}
