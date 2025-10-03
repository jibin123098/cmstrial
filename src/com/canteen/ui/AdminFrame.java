package com.canteen.ui;

import com.canteen.dao.MenuItemDAO;
import com.canteen.model.MenuItem;
import com.canteen.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AdminFrame extends JFrame {
    private User user;
    private DefaultListModel<MenuItem> model = new DefaultListModel<>();
    private JList<MenuItem> jlist = new JList<>(model);

    public AdminFrame(User u) {
        this.user = u;
        refresh();
        JScrollPane sp = new JScrollPane(jlist);
        sp.setBounds(10,10,360,200);
        JLabel newStockLbl = new JLabel("New Stock:");
        JTextField stockField = new JTextField("0",5);
        JButton updateBtn = new JButton("Update Stock");
        newStockLbl.setBounds(10,220,80,25); stockField.setBounds(90,220,60,25);
        updateBtn.setBounds(160,220,130,25);
        add(sp); add(newStockLbl); add(stockField); add(updateBtn);

        // 🔁 Back Button
        JButton backBtn = new JButton("Back");
        backBtn.setBounds(150, 250, 70, 25); // Adjust based on layout
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new UserSelectionFrame().setVisible(true);
        });


        updateBtn.addActionListener((ActionEvent e) -> {
            MenuItem sel = jlist.getSelectedValue();
            if (sel == null) { JOptionPane.showMessageDialog(this, "Select item"); return; }
            try {
                int s = Integer.parseInt(stockField.getText());
                if (s < 0) throw new NumberFormatException();
                MenuItemDAO.updateStock(sel.getId(), s);
                JOptionPane.showMessageDialog(this, "Stock updated");
                refresh();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid number"); }
        });

        setLayout(null);
        Dimension screenSize=Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize.width,screenSize.height);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void refresh() {
        model.clear();
        MenuItemDAO.getAll().forEach(model::addElement);
    }
}
