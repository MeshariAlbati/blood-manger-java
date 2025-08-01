package com.bloodmanager.ui.panels;


import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.prefs.Preferences;

public class SettingsPanel extends JPanel {
    private final Preferences prefs = Preferences.userNodeForPackage(SettingsPanel.class);
    private JTextField dbHostField;
    private JTextField dbPortField;
    private JTextField dbNameField;
    private JTextField dbUserField;
    private JPasswordField dbPasswordField;
    private JSpinner criticalLevelSpinner;
    private JCheckBox autoRefreshCheck;
    private JSpinner refreshIntervalSpinner;
    private JComboBox<String> themeCombo;
    
    public SettingsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createSettingsPanel();
    }
    
    private void createSettingsPanel() {
        // Create main scroll pane
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Database Settings Section
        mainPanel.add(createSectionPanel("Database Settings", createDatabasePanel()));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // System Settings Section
        mainPanel.add(createSectionPanel("System Settings", createSystemPanel()));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Appearance Settings Section
        mainPanel.add(createSectionPanel("Appearance Settings", createAppearancePanel()));
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Notification Settings Section
        mainPanel.add(createSectionPanel("Notification Settings", createNotificationPanel()));
        
        // Add to scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add save button at bottom
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        
        ModernButton saveBtn = new ModernButton("💾 Save Settings");
        saveBtn.addActionListener(e -> saveSettings());
        
        ModernButton resetBtn = new ModernButton("↺ Reset to Default");
        resetBtn.addActionListener(e -> resetSettings());
        
        buttonPanel.add(resetBtn);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(saveBtn);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Load current settings
        loadSettings();
    }
    
    private JPanel createSectionPanel(String title, JPanel contentPanel) {
        JPanel sectionPanel = new JPanel(new BorderLayout());
        sectionPanel.setBackground(Color.WHITE);
        sectionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        sectionPanel.add(titleLabel, BorderLayout.NORTH);
        sectionPanel.add(contentPanel, BorderLayout.CENTER);
        
        return sectionPanel;
    }
    
    private JPanel createDatabasePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Database connection settings
        dbHostField = new JTextField(20);
        dbPortField = new JTextField(6);
        dbNameField = new JTextField(20);
        dbUserField = new JTextField(20);
        dbPasswordField = new JPasswordField(20);
        
        // Add components
        addLabelAndField(panel, "Host:", dbHostField, gbc);
        addLabelAndField(panel, "Port:", dbPortField, gbc);
        addLabelAndField(panel, "Database Name:", dbNameField, gbc);
        addLabelAndField(panel, "Username:", dbUserField, gbc);
        addLabelAndField(panel, "Password:", dbPasswordField, gbc);
        
        // Test connection button
        gbc.gridx = 1;
        gbc.gridy++;
        ModernButton testBtn = new ModernButton("🔄 Test Connection");
        testBtn.addActionListener(e -> testConnection());
        panel.add(testBtn, gbc);
        
        return panel;
    }
    
    private JPanel createSystemPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Critical blood level setting
        criticalLevelSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        addLabelAndField(panel, "Critical Blood Level (Units):", criticalLevelSpinner, gbc);
        
        // Auto refresh settings
        autoRefreshCheck = new JCheckBox("Enable Auto Refresh");
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        panel.add(autoRefreshCheck, gbc);
        
        refreshIntervalSpinner = new JSpinner(new SpinnerNumberModel(30, 5, 3600, 5));
        gbc.gridy++;
        gbc.gridwidth = 1;
        addLabelAndField(panel, "Refresh Interval (seconds):", refreshIntervalSpinner, gbc);
        
        return panel;
    }
    
    private JPanel createAppearancePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Theme selector
        themeCombo = new JComboBox<>(new String[]{"Light", "Dark", "System Default"});
        addLabelAndField(panel, "Theme:", themeCombo, gbc);
        
        return panel;
    }
    
    private JPanel createNotificationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Notification settings
        JCheckBox criticalAlertCheck = new JCheckBox("Critical Blood Level Alerts");
        JCheckBox appointmentAlertCheck = new JCheckBox("Appointment Reminders");
        JCheckBox systemAlertCheck = new JCheckBox("System Notifications");
        
        gbc.gridwidth = 2;
        panel.add(criticalAlertCheck, gbc);
        gbc.gridy++;
        panel.add(appointmentAlertCheck, gbc);
        gbc.gridy++;
        panel.add(systemAlertCheck, gbc);
        
        return panel;
    }
    
    private void addLabelAndField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc) {
        JLabel label = new JLabel(labelText);
        gbc.gridx = 0;
        panel.add(label, gbc);
        
        gbc.gridx = 1;
        panel.add(field, gbc);
        
        gbc.gridy++;
    }
    
    private void loadSettings() {
        // Load database settings
        dbHostField.setText(prefs.get("db.host", "localhost"));
        dbPortField.setText(prefs.get("db.port", "3306"));
        dbNameField.setText(prefs.get("db.name", "bloodmanager"));
        dbUserField.setText(prefs.get("db.user", "root"));
        dbPasswordField.setText(prefs.get("db.password", ""));
        
        // Load system settings
        criticalLevelSpinner.setValue(prefs.getInt("system.criticalLevel", 5));
        autoRefreshCheck.setSelected(prefs.getBoolean("system.autoRefresh", true));
        refreshIntervalSpinner.setValue(prefs.getInt("system.refreshInterval", 30));
        
        // Load appearance settings
        themeCombo.setSelectedItem(prefs.get("appearance.theme", "System Default"));
    }
    
    private void saveSettings() {
        try {
            // Save database settings
            prefs.put("db.host", dbHostField.getText());
            prefs.put("db.port", dbPortField.getText());
            prefs.put("db.name", dbNameField.getText());
            prefs.put("db.user", dbUserField.getText());
            prefs.put("db.password", new String(dbPasswordField.getPassword()));
            
            // Save system settings
            prefs.putInt("system.criticalLevel", (Integer) criticalLevelSpinner.getValue());
            prefs.putBoolean("system.autoRefresh", autoRefreshCheck.isSelected());
            prefs.putInt("system.refreshInterval", (Integer) refreshIntervalSpinner.getValue());
            
            // Save appearance settings
            prefs.put("appearance.theme", themeCombo.getSelectedItem().toString());
            
            // Update database connection
            DatabaseConnection.updateConnectionSettings(
                dbHostField.getText(),
                Integer.parseInt(dbPortField.getText()),
                dbNameField.getText(),
                dbUserField.getText(),
                new String(dbPasswordField.getPassword())
            );
            
            JOptionPane.showMessageDialog(this,
                "Settings saved successfully!\nSome changes may require a restart to take effect.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error saving settings: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resetSettings() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to reset all settings to default values?",
            "Reset Settings",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                prefs.clear();
                loadSettings();
                JOptionPane.showMessageDialog(this,
                    "Settings have been reset to default values.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error resetting settings: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void testConnection() {
        try {
            Connection testConn = DriverManager.getConnection(
                String.format("jdbc:mysql://%s:%s/%s",
                    dbHostField.getText(),
                    dbPortField.getText(),
                    dbNameField.getText()
                ),
                dbUserField.getText(),
                new String(dbPasswordField.getPassword())
            );
            testConn.close();
            
            JOptionPane.showMessageDialog(this,
                "Database connection successful!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Database connection failed: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 