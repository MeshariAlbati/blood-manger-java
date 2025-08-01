package com.bloodmanager.ui.panels;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.data.UserManager;
import com.bloodmanager.ui.MainFrame;
import com.bloodmanager.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class LoginPanel extends JPanel {
    private final MainFrame mainFrame;
    private final CardLayout formCardLayout;
    private final JPanel formPanel;
    private final ModernComboBox loginRoleComboBox;
    private final ModernComboBox signupRoleComboBox;
    
    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 245, 245)); // Light gray background
        
        // Create components
        formCardLayout = new CardLayout();
        formPanel = new JPanel(formCardLayout);
        formPanel.setOpaque(false);
        
        // Initialize role combo boxes with proper styling
        loginRoleComboBox = new ModernComboBox(UIConstants.USER_ROLES);
        signupRoleComboBox = new ModernComboBox(UIConstants.USER_ROLES);
        
        // Set minimum sizes for combo boxes
        Dimension comboBoxSize = new Dimension(200, 30);
        loginRoleComboBox.setMinimumSize(comboBoxSize);
        signupRoleComboBox.setMinimumSize(comboBoxSize);
        
        // Set up the main panel
        setupMainPanel();
        
        // Create and add the login and signup forms
        createLoginForm();
        createSignupForm();
        
        // Add form panel to main panel with proper constraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 20, 20, 20); // Add padding around the form
        add(formPanel, gbc);
        
        // Add listeners
        setupListeners();
        
        // Show login form by default
        formCardLayout.show(formPanel, "LOGIN");
    }
    
    private void setupMainPanel() {
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Create a label for the logo
        JLabel logoLabel = new JLabel();
        try {
            BufferedImage logoImage = ImageIO.read(getClass().getResourceAsStream("/images/OurLogo.png"));
            // Scale the image to fit the desired size while maintaining aspect ratio
            double scale = Math.min(
                (double) UIConstants.LOGO_SIZE / logoImage.getWidth(),
                (double) UIConstants.LOGO_SIZE / logoImage.getHeight()
            );
            
            int scaledWidth = (int) (logoImage.getWidth() * scale);
            int scaledHeight = (int) (logoImage.getHeight() * scale);
            
            Image scaledImage = logoImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to text if image loading fails
            logoLabel.setText("🩸");
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        }
        logoLabel.setPreferredSize(new Dimension(UIConstants.LOGO_SIZE, UIConstants.LOGO_SIZE));
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        add(logoLabel, gbc);
        
        // Welcome message
        JPanel welcomePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        welcomePanel.setOpaque(false);
        
        JLabel welcomeLabel = new JLabel("Welcome to Our Blood Bank");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, UIConstants.HEADER_FONT_SIZE));
        welcomeLabel.setForeground(UIConstants.PRIMARY_COLOR);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel subtitleLabel = new JLabel("Together, We Save Lives!");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, UIConstants.HEADER_FONT_SIZE - 4));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        welcomePanel.add(welcomeLabel);
        welcomePanel.add(subtitleLabel);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        add(welcomePanel, gbc);
    }
    
    private void createLoginForm() {
        JPanel loginForm = new JPanel(new GridBagLayout());
        loginForm.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0; // Add this to ensure components take full width

        // Role selection panel
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        rolePanel.setOpaque(false);
        
        // Style the role label
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roleLabel.setForeground(UIConstants.PRIMARY_COLOR);
        rolePanel.add(roleLabel);
        
        // Style the combo box
        loginRoleComboBox.setPreferredSize(new Dimension(200, 30));
        loginRoleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rolePanel.add(loginRoleComboBox);
        
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 0, 15, 0); // Add more space after role selection
        loginForm.add(rolePanel, gbc);
        
        // Username field with icon
        IconTextField usernameField = new IconTextField(false, "Username");
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 5, 0); // Reset insets to normal
        loginForm.add(usernameField, gbc);
        
        // Password field with icon
        IconTextField passwordField = new IconTextField(true, "Password");
        gbc.gridy = 2;
        loginForm.add(passwordField, gbc);
        
        // Login button
        ModernButton loginButton = new ModernButton("Login");
        loginButton.addActionListener(e -> handleLogin(usernameField.getText(), passwordField.getText()));
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 0, 5, 0);
        loginForm.add(loginButton, gbc);
        
        // Sign up link
        JPanel signupLinkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        signupLinkPanel.setOpaque(false);
        JLabel signupLink = new JLabel("New? Sign up");
        signupLink.setForeground(UIConstants.PRIMARY_COLOR);
        signupLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                formCardLayout.show(formPanel, "SIGNUP");
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                signupLink.setText("<html><u>New? Sign up</u></html>");
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                signupLink.setText("New? Sign up");
            }
        });
        signupLinkPanel.add(signupLink);
        
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 5, 0);
        loginForm.add(signupLinkPanel, gbc);
        
        formPanel.add(loginForm, "LOGIN");
    }
    
    private void createSignupForm() {
        JPanel signupForm = new JPanel(new GridBagLayout());
        signupForm.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;

        // Role selection panel
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        rolePanel.setOpaque(false);
        
        // Style the role label
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roleLabel.setForeground(UIConstants.PRIMARY_COLOR);
        rolePanel.add(roleLabel);
        
        // Style the combo box
        signupRoleComboBox.setPreferredSize(new Dimension(200, 30));
        signupRoleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rolePanel.add(signupRoleComboBox);
        
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 0, 15, 0);
        signupForm.add(rolePanel, gbc);
        
        // Full name field with icon
        IconTextField fullNameField = new IconTextField(false, "Full Name");
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 5, 0);
        signupForm.add(fullNameField, gbc);
        
        // Username field with icon
        IconTextField usernameField = new IconTextField(false, "Username");
        gbc.gridy = 2;
        signupForm.add(usernameField, gbc);
        
        // Password field with icon
        IconTextField passwordField = new IconTextField(true, "Password");
        gbc.gridy = 3;
        signupForm.add(passwordField, gbc);

        // Blood Type selection
        JPanel bloodTypePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        bloodTypePanel.setOpaque(false);
        JLabel bloodTypeLabel = new JLabel("Blood Type:");
        bloodTypeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bloodTypeLabel.setForeground(UIConstants.PRIMARY_COLOR);
        bloodTypePanel.add(bloodTypeLabel);
        
        JComboBox<String> bloodTypeComboBox = new ModernComboBox(UIConstants.BLOOD_TYPES);
        bloodTypeComboBox.setPreferredSize(new Dimension(200, 30));
        bloodTypePanel.add(bloodTypeComboBox);
        
        gbc.gridy = 4;
        signupForm.add(bloodTypePanel, gbc);

        // Address field with location icon
        IconTextField addressField = new IconTextField(false, "Address", "/images/location.png");
        gbc.gridy = 5;
        signupForm.add(addressField, gbc);

        // Donor-specific fields panel
        JPanel donorFieldsPanel = new JPanel(new GridBagLayout());
        donorFieldsPanel.setOpaque(false);
        GridBagConstraints donorGbc = new GridBagConstraints();
        donorGbc.fill = GridBagConstraints.HORIZONTAL;
        donorGbc.insets = new Insets(5, 0, 5, 0);
        donorGbc.weightx = 1.0;

        IconTextField weightField = new IconTextField(false, "Weight (kg)", "/images/weight.png");
        donorGbc.gridy = 0;
        donorFieldsPanel.add(weightField, donorGbc);

        IconTextField heightField = new IconTextField(false, "Height (cm)", "/images/height.png");
        donorGbc.gridy = 1;
        donorFieldsPanel.add(heightField, donorGbc);

        // Receiver-specific fields panel
        JPanel receiverFieldsPanel = new JPanel(new GridBagLayout());
        receiverFieldsPanel.setOpaque(false);
        GridBagConstraints receiverGbc = new GridBagConstraints();
        receiverGbc.fill = GridBagConstraints.HORIZONTAL;
        receiverGbc.insets = new Insets(5, 0, 5, 0);
        receiverGbc.weightx = 1.0;

        IconTextField medicalConditionField = new IconTextField(false, "Medical Condition", "/images/hospital.png");
        receiverGbc.gridy = 0;
        receiverFieldsPanel.add(medicalConditionField, receiverGbc);

        // Add role-specific panels
        gbc.gridy = 6;
        signupForm.add(donorFieldsPanel, gbc);
        signupForm.add(receiverFieldsPanel, gbc);
        
        // Initially hide both panels
        donorFieldsPanel.setVisible(false);
        receiverFieldsPanel.setVisible(false);

        // Add role selection listener to show/hide appropriate fields
        signupRoleComboBox.addItemListener(e -> {
            String selectedRole = (String) e.getItem();
            donorFieldsPanel.setVisible("Donor".equals(selectedRole));
            receiverFieldsPanel.setVisible("Receiver".equals(selectedRole));
            signupForm.revalidate();
            signupForm.repaint();
        });
        
        // Sign up button
        ModernButton signupButton = new ModernButton("Sign Up");
        signupButton.addActionListener(e -> handleSignup(
            fullNameField.getText(),
            usernameField.getText(),
            passwordField.getText(),
            (String) bloodTypeComboBox.getSelectedItem(),
            addressField.getText(),
            weightField.getText(),
            heightField.getText(),
            medicalConditionField.getText()
        ));
        gbc.gridy = 7;
        gbc.insets = new Insets(20, 0, 5, 0);
        signupForm.add(signupButton, gbc);

        // Back to login link
        JPanel loginLinkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginLinkPanel.setOpaque(false);
        JLabel loginLink = new JLabel("Already have an account? Login");
        loginLink.setForeground(UIConstants.PRIMARY_COLOR);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                formCardLayout.show(formPanel, "LOGIN");
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginLink.setText("<html><u>Already have an account? Login</u></html>");
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginLink.setText("Already have an account? Login");
            }
        });
        loginLinkPanel.add(loginLink);
        
        gbc.gridy = 8;
        gbc.insets = new Insets(10, 0, 5, 0);
        signupForm.add(loginLinkPanel, gbc);
        
        formPanel.add(signupForm, "SIGNUP");
    }
    
    private void setupListeners() {
        // Handle role selection changes for login
        loginRoleComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedRole = (String) e.getItem();
                if ("Admin".equals(selectedRole)) {
                    // For admin, always show login form and hide signup option
                    formCardLayout.show(formPanel, "LOGIN");
                    // Find and hide the signup link panel
                    Component[] components = ((JPanel)formPanel.getComponent(0)).getComponents();
                    for (Component c : components) {
                        if (c instanceof JPanel && ((JPanel)c).getComponentCount() > 0 
                            && ((JPanel)c).getComponent(0) instanceof JLabel 
                            && ((JLabel)((JPanel)c).getComponent(0)).getText().contains("Sign up")) {
                            c.setVisible(false);
                            break;
                        }
                    }
                } else {
                    // For other roles, show signup link
                    Component[] components = ((JPanel)formPanel.getComponent(0)).getComponents();
                    for (Component c : components) {
                        if (c instanceof JPanel && ((JPanel)c).getComponentCount() > 0 
                            && ((JPanel)c).getComponent(0) instanceof JLabel 
                            && ((JLabel)((JPanel)c).getComponent(0)).getText().contains("Sign up")) {
                            c.setVisible(true);
                            break;
                        }
                    }
                }
            }
        });

        // Handle role selection changes for signup
        signupRoleComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedRole = (String) e.getItem();
                if ("Admin".equals(selectedRole)) {
                    // Don't allow admin signup
                    signupRoleComboBox.setSelectedItem("Donor");
                    JOptionPane.showMessageDialog(this,
                        "Admin accounts cannot be created through signup",
                        "Invalid Role",
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        });
    }
    
    private void handleLogin(String username, String password) {
        String role = (String) loginRoleComboBox.getSelectedItem();
        
        System.out.println("Attempting login - Username: " + username + ", Role: " + role);
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (UserManager.authenticate(username, password, role)) {
            System.out.println("Authentication successful");
            mainFrame.setUserSession(username, role);
            
            // Create and show appropriate dashboard based on role
            switch (role) {
                case "Admin" -> {
                    System.out.println("Showing Admin Dashboard");
                    showAdminDashboard();
                }
                case "Donor" -> {
                    System.out.println("Showing Donor Dashboard");
                    showDonorDashboard();
                }
                case "Receiver" -> {
                    System.out.println("Showing Receiver Dashboard");
                    showReceiverDashboard();
                }
            }
        } else {
            System.out.println("Authentication failed");
            JOptionPane.showMessageDialog(this,
                "Invalid username, password, or role",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleSignup(String fullName, String username, String password, 
                            String bloodType, String address, String weight, 
                            String height, String medicalCondition) {
        String role = (String) signupRoleComboBox.getSelectedItem();
        
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || 
            bloodType == null || address.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all required fields",
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Additional validation for donor fields
        if ("Donor".equals(role)) {
            if (weight.isEmpty() || height.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please fill in weight and height",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double weightValue = Double.parseDouble(weight);
                double heightValue = Double.parseDouble(height);
                if (weightValue <= 0 || heightValue <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid weight and height values",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Additional validation for receiver fields
        if ("Receiver".equals(role) && medicalCondition.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your medical condition",
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (UserManager.registerUser(username, password, fullName, role, bloodType, address,
                                   weight, height, medicalCondition)) {
            mainFrame.setUserSession(username, role);
            
            // Create and show appropriate dashboard based on role
            switch (role) {
                case "Donor" -> showDonorDashboard();
                case "Receiver" -> showReceiverDashboard();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Username already exists or registration failed",
                "Registration Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAdminDashboard() {
        AdminDashboard adminDashboard = new AdminDashboard(mainFrame);
        mainFrame.addPanel(adminDashboard, "ADMIN_DASHBOARD");
        mainFrame.switchToPanel("ADMIN_DASHBOARD");
    }
    
    private void showDonorDashboard() {
        System.out.println("Creating DonorDashboard for user: " + mainFrame.getCurrentUser());
        try {
            DonorDashboard donorDashboard = new DonorDashboard(mainFrame);
            System.out.println("DonorDashboard created successfully");
            mainFrame.addPanel(donorDashboard, "DONOR_DASHBOARD");
            System.out.println("DonorDashboard added to mainFrame");
            mainFrame.switchToPanel("DONOR_DASHBOARD");
            System.out.println("Switched to DONOR_DASHBOARD panel");
        } catch (Exception e) {
            System.out.println("Error creating DonorDashboard: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error creating donor dashboard: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showReceiverDashboard() {
        try {
            ReceiverDashboard receiverDashboard = new ReceiverDashboard(mainFrame);
            mainFrame.addPanel(receiverDashboard, "RECEIVER_DASHBOARD");
            mainFrame.switchToPanel("RECEIVER_DASHBOARD");
        } catch (Exception e) {
            System.out.println("Error creating ReceiverDashboard: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error creating receiver dashboard: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 