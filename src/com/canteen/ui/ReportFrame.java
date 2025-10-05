package com.canteen.ui;

import com.canteen.dao.ReportDAO;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReportFrame extends JFrame {

    private JTextArea reportArea = new JTextArea();

    public ReportFrame() {
        setTitle("Sales Report");
        setLayout(new BorderLayout());

        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);

        add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Report");
        add(refreshBtn, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadReport());

        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        loadReport();
    }

    private void loadReport() {
        reportArea.setText("");
        try {
            String summary = ReportDAO.getDailySalesSummary();
            List<String> orderSummaries = ReportDAO.getTodayOrderSummaries();

            reportArea.append("=== Daily Sales Summary ===\n");
            reportArea.append(summary + "\n\n");

            reportArea.append("=== Today's Orders ===\n");
            for (String order : orderSummaries) {
                reportArea.append(order + "\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load report");
        }
    }
}
