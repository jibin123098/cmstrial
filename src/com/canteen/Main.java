package com.canteen;

import com.canteen.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new com.canteen.ui.UserSelectionFrame().setVisible(true);
        });
    }
}

