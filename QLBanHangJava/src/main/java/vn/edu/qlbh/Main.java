package vn.edu.qlbh;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import vn.edu.qlbh.ui.MainForm;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MainForm().setVisible(true);
        });
    }
}
