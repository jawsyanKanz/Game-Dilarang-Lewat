package benteng;

import benteng.view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Tema bawaan Java dipakai: " + e.getMessage());
            }
            new MainFrame().setVisible(true);
        });
    }
}
