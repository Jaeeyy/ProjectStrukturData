package com.miniengine;

import com.miniengine.ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Mengaktifkan tema Modern FlatLaf Light
                // Jika ingin tema gelap (Dark Mode), ganti menjadi: com.formdev.flatlaf.FlatDarkLaf
                javax.swing.UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (Exception ignored) {
                try {
                    javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
                } catch (Exception var2) {
                    // Pakai default swing jika semuanya gagal
                }
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}