package com.bloodmanager.ui.panels;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.ui.MainFrame;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.event.*;

import com.bloodmanager.data.DatabaseConnection;

public class AdminDashboard extends JPanel {
    private final MainFrame mainFrame;
    private JPanel sidebarPanel;
    private JPanel contentPanel;
   
    private Timer refreshTimer;
    
    private NavButtonPanel[] navigationButtons;
    
    public AdminDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createHeader();
        createSidebar();
        createContentPanel();
        showDashboardOverview();
        
        // Start auto-refresh timer "every 30 seconds"
        refreshTimer = new Timer(30000, e -> updateDashboardData());
        refreshTimer.start();
    }
    
    @Override
    public void removeNotify() {
        super.removeNotify();
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
    
    private void createSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(Color.WHITE);
        sidebarPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        
        // Add navigation buttons
        createNavigationButtons();
        
        add(sidebarPanel, BorderLayout.WEST);
    }
    
    private void createNavigationButtons() {
        String[][] buttons = {
            {"Dashboard", "📊"},
            {"Manage Users", "👥"},
            {"Appointments", "📅"},
            {"Blood Stock", "🩸"},
            {"Reports", "📈"},
            {"Settings", "⚙️"}
        };
        
        navigationButtons = new NavButtonPanel[buttons.length];
        
        for (int i = 0; i < buttons.length; i++) {
            navigationButtons[i] = createNavButton(buttons[i][0], buttons[i][1]);
            if (i == 0) navigationButtons[i].setSelected(true);
            sidebarPanel.add(navigationButtons[i]);
            sidebarPanel.add(Box.createVerticalStrut(10));
        }
    }
    
    private void handleNavigation(String buttonText, NavButtonPanel clickedButton) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        switch (buttonText) {
            case "Dashboard":
                cl.show(contentPanel, "DASHBOARD");
                break;
            case "Manage Users":
                cl.show(contentPanel, "MANAGE_USERS");
                break;
            case "Appointments":
                cl.show(contentPanel, "APPOINTMENTS");
                break;
            case "Blood Stock":
                cl.show(contentPanel, "BLOOD_STOCK");
                break;
            case "Reports":
                cl.show(contentPanel, "REPORTS");
                break;
            case "Settings":
                cl.show(contentPanel, "SETTINGS");
                break;
        }
        
        // Update button selection state
        for (NavButtonPanel btn : navigationButtons) {
            btn.setSelected(btn == clickedButton);
        }
    }
    
    private void createContentPanel() {
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(Color.WHITE);
        
        // Add panels for each section
        contentPanel.add(createDashboardOverview(), "DASHBOARD");
        contentPanel.add(new ManageUsersPanel(), "MANAGE_USERS");
        contentPanel.add(new ManageAppointmentsPanel(), "APPOINTMENTS");
        contentPanel.add(new ManageBloodStockPanel(), "BLOOD_STOCK");
        contentPanel.add(new ReportsPanel(), "REPORTS");
        contentPanel.add(new SettingsPanel(), "SETTINGS");
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createDashboardOverview() {
        JPanel overviewPanel = new JPanel(new BorderLayout(15, 15));
        overviewPanel.setOpaque(false);
        
        // Create statistics cards panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        statsPanel.setOpaque(false);
        
        // Add statistics cards
        statsPanel.add(createStatCard("Total Donors", "0", "👥"));
        statsPanel.add(createStatCard("Total Receivers", "0", "🏥"));
        statsPanel.add(createStatCard("Appointments Today", "0", "📅"));
        statsPanel.add(createStatCard("Critical Blood Types", "0", "⚠️"));
        
        overviewPanel.add(statsPanel, BorderLayout.NORTH);
        
        // Add a chart panel (placeholder for now)
        JPanel chartPanel = new JPanel();
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        chartPanel.setPreferredSize(new Dimension(0, 300));
        overviewPanel.add(chartPanel, BorderLayout.CENTER);
        
        return overviewPanel;
    }
    
    private JPanel createStatCard(String title, String value, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Icon and title panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        
        // Value label
        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(UIConstants.PRIMARY_COLOR);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 0));
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void updateDashboardData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            JPanel statsPanel = (JPanel) ((JPanel) contentPanel.getComponent(0)).getComponent(0);
            
            // Update total donors
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM Donor")) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    JPanel donorCard = (JPanel) statsPanel.getComponent(0);
                    JLabel valueLabel = (JLabel) donorCard.getComponent(1);
                    valueLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }
            
            // Update total receivers
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM Receiver")) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    JPanel receiverCard = (JPanel) statsPanel.getComponent(1);
                    JLabel valueLabel = (JLabel) receiverCard.getComponent(1);
                    valueLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }
            
            // Update appointments today
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM Appointment WHERE DATE(Date) = CURDATE()")) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    JPanel appointmentCard = (JPanel) statsPanel.getComponent(2);
                    JLabel valueLabel = (JLabel) appointmentCard.getComponent(1);
                    valueLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }
            
            // Update critical blood types
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT COUNT(DISTINCT BloodType) FROM Bloodstock GROUP BY BloodType HAVING SUM(Quantity) < 5")) {
                ResultSet rs = stmt.executeQuery();
                JPanel criticalCard = (JPanel) statsPanel.getComponent(3);
                JLabel valueLabel = (JLabel) criticalCard.getComponent(1);
                int criticalCount = 0;
                while (rs.next()) {
                    criticalCount++;
                }
                valueLabel.setText(criticalCount + " types");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error updating dashboard data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showDashboardOverview() {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, "DASHBOARD");
        
        // Update the selected state of the Dashboard button
        for (NavButtonPanel btn : navigationButtons) {
            btn.setSelected(btn.text.equals("Dashboard"));
        }
    }

    private void createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Profile section
        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        profilePanel.setOpaque(false);

        // Avatar
        JLabel avatarLabel = new JLabel(mainFrame.getCurrentUser().substring(0, 1).toUpperCase()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = Math.min(getWidth(), getHeight());
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                g2.setColor(UIConstants.PRIMARY_COLOR);
                g2.fillOval(x, y, size, size);
                
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(getText(), textX, textY);
                
                g2.dispose();
            }
        };
        avatarLabel.setPreferredSize(new Dimension(36, 36));
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Welcome text
        JLabel welcomeLabel = new JLabel("Welcome, " + mainFrame.getCurrentUser());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        profilePanel.add(avatarLabel);
        profilePanel.add(welcomeLabel);

        // Logout button
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        
        ModernButton logoutBtn = new ModernButton("Logout");
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.addActionListener(e -> mainFrame.logout());
        
        actionPanel.add(logoutBtn);

        headerPanel.add(profilePanel, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private NavButtonPanel createNavButton(String text, String icon) {
        NavButtonPanel button = new NavButtonPanel(text, icon);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleNavigation(text, button);
            }
        });
        return button;
    }

    // Inner class for navigation buttons
    private class NavButtonPanel extends JPanel {
        private boolean isSelected;
        private final String text;
        private final String icon;
        
        public NavButtonPanel(String text, String icon) {
            this.text = text;
            this.icon = icon;
            this.isSelected = false;
            
            setLayout(new BorderLayout());
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!isSelected) {
                        setBackground(new Color(240, 240, 245));
                        repaint();
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!isSelected) {
                        setBackground(null);
                        repaint();
                    }
                }
            });
        }
        
        public void setSelected(boolean selected) {
            this.isSelected = selected;
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw background
            if (isSelected) {
                g2.setColor(UIConstants.PRIMARY_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (getBackground() != null) {
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            
            // Draw text and icon
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int iconWidth = fm.stringWidth(icon);
            int totalWidth = iconWidth + 10 + textWidth;
            int x = (getWidth() - totalWidth) / 2;
            int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
            
            g2.setColor(isSelected ? Color.WHITE : Color.BLACK);
            g2.drawString(icon, x, y);
            g2.drawString(text, x + iconWidth + 10, y);
            
            g2.dispose();
        }
    }
} 