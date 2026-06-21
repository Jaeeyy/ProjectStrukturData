package com.miniengine;

import com.miniengine.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // pakai default look and feel kalau gagal
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
