package com.bloodmanager.ui;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.ui.panels.LoginPanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private String currentUser;
    private String userRole;

    public MainFrame() {
        setTitle(UIConstants.APP_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        
        // Initialize card layout and content panel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        add(contentPanel);
        
        // Initialize login panel
        LoginPanel loginPanel = new LoginPanel(this);
        contentPanel.add(loginPanel, "LOGIN");
        
        // Show login panel initially
        cardLayout.show(contentPanel, "LOGIN");
    }
    
    public void switchToPanel(String panelName) {
        cardLayout.show(contentPanel, panelName);
    }
    
    public void setUserSession(String username, String role) {
        this.currentUser = username;
        this.userRole = role;
    }
    
    public String getCurrentUser() {
        return currentUser;
    }
    
    public String getUserRole() {
        return userRole;
    }
    
    public void logout() {
        currentUser = null;
        userRole = null;
        switchToPanel("LOGIN");
    }
    
    public void addPanel(JPanel panel, String name) {
        contentPanel.add(panel, name);
    }
} 