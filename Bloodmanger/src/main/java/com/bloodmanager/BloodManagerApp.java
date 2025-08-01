package com.bloodmanager;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.ui.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class BloodManagerApp {
    public static void main(String[] args) {
        // Set up FlatLaf look and feel
        FlatLightLaf.setup();
        
        // Configure UI defaults
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.thumbArc", 8);
        UIManager.put("ScrollBar.trackArc", 8);
        
        // Set default font
        Font defaultFont = new Font("Segoe UI", Font.PLAIN, UIConstants.NORMAL_FONT_SIZE);
        UIManager.put("defaultFont", defaultFont);
        
        // Launch the application
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Error starting the application: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
} 