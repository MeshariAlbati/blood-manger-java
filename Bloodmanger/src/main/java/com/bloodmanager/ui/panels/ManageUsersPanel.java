package com.bloodmanager.ui.panels;


import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageUsersPanel extends JPanel {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> userTypeCombo;
    private JTextField searchField;
    
    public ManageUsersPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create top panel with controls
        createTopPanel();
        
        // Create table
        createTable();
        
        // Load initial data
        loadUserData();
    }
    
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setOpaque(false);
        
        // User type filter
        userTypeCombo = new JComboBox<>(new String[]{"All Users", "Donors", "Receivers"});
        userTypeCombo.addActionListener(e -> loadUserData());
        
        // Search field
        searchField = new JTextField(20);
        searchField.putClientProperty("JTextField.placeholderText", "Search users...");
        
        // Search button
        ModernButton searchBtn = new ModernButton("🔍 Search");
        searchBtn.addActionListener(e -> loadUserData());
        
        // Add new user button
        ModernButton addBtn = new ModernButton("➕ Add User");
        addBtn.addActionListener(e -> showAddUserDialog());
        
        topPanel.add(new JLabel("Filter:"));
        topPanel.add(userTypeCombo);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(addBtn);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createTable() {
        // Create table model with columns
        tableModel = new DefaultTableModel(
            new Object[]{"ID", "Name", "Type", "Contact", "Actions"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == tableModel.getColumnCount() - 1; // Only actions column is editable
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setFillsViewportHeight(true);
        userTable.setRowHeight(35);
        
        // Add action buttons to the table
        userTable.getColumnModel().getColumn(4).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(false);
            
            ModernButton deleteBtn = new ModernButton("Delete");
            deleteBtn.setBackground(new Color(220, 53, 69));
            deleteBtn.addActionListener(e -> deleteUser(row));
            
            panel.add(deleteBtn);
            return panel;
        });
        
        // Add cell editor to make buttons clickable
        userTable.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            private final ModernButton deleteBtn = new ModernButton("Delete");
            
            {
                deleteBtn.setBackground(new Color(220, 53, 69));
                panel.setOpaque(false);
                panel.add(deleteBtn);
                
                deleteBtn.addActionListener(e -> {
                    fireEditingStopped();
                    deleteUser(userTable.getSelectedRow());
                });
            }
            
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                                                       boolean isSelected, int row, int column) {
                return panel;
            }
        });
        
        // Adjust column widths
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        
        // Add table to scroll pane
        JScrollPane scrollPane = new JScrollPane(userTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadUserData() {
        tableModel.setRowCount(0); // Clear existing data
        
        String query = "";
        String searchText = "%" + searchField.getText() + "%";
        
        switch (userTypeCombo.getSelectedItem().toString()) {
            case "Donors" -> query = """
                SELECT d.DonorID, u.FullName, 'Donor' as Type, u.Contact_Info
                FROM Donor d
                JOIN User u ON d.ID = u.ID
                WHERE u.FullName LIKE ?
                """;
            case "Receivers" -> query = """
                SELECT r.ID, u.FullName, 'Receiver' as Type, u.Contact_Info
                FROM Receiver r
                JOIN User u ON r.ID = u.ID
                WHERE u.FullName LIKE ?
                """;
            default -> query = """
                SELECT d.DonorID as ID, u.FullName, 'Donor' as Type, u.Contact_Info
                FROM Donor d
                JOIN User u ON d.ID = u.ID
                WHERE u.FullName LIKE ?
                UNION
                SELECT r.ID, u.FullName, 'Receiver' as Type, u.Contact_Info
                FROM Receiver r
                JOIN User u ON r.ID = u.ID
                WHERE u.FullName LIKE ?
                """;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, searchText);
            if (userTypeCombo.getSelectedItem().toString().equals("All Users")) {
                stmt.setString(2, searchText);
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("ID"),
                    rs.getString("FullName"),
                    rs.getString("Type"),
                    rs.getString("Contact_Info"),
                    "actions" // This will be replaced by buttons in the renderer
                });
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading user data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddUserDialog() {
        // Create dialog
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New User", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // Create form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Add form fields
        String[] labels = {"Full Name:", "User Type:", "Contact Info:", "Username:", "Password:"};
        JTextField[] fields = new JTextField[4];
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Donor", "Receiver"});
        JPasswordField passwordField = new JPasswordField(20);
        
        for (int i = 0; i < labels.length; i++) {
            formPanel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            
            if (i == 1) {
                formPanel.add(typeCombo, gbc);
            } else if (i == 4) {
                formPanel.add(passwordField, gbc);
            } else {
                fields[i > 1 ? i - 1 : i] = new JTextField(20);
                formPanel.add(fields[i > 1 ? i - 1 : i], gbc);
            }
            
            gbc.gridx = 0;
            gbc.gridy++;
        }
        
        // Add buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ModernButton saveBtn = new ModernButton("Save");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            // Validate input
            if (fields[0].getText().isEmpty() || fields[2].getText().isEmpty() || 
                fields[3].getText().isEmpty() || passwordField.getPassword().length == 0) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Save user
            if (saveNewUser(
                fields[0].getText(), // Full name
                typeCombo.getSelectedItem().toString(), // User type
                fields[2].getText(), // Contact info
                fields[3].getText(), // Username
                new String(passwordField.getPassword()) // Password
            )) {
                dialog.dispose();
                loadUserData(); // Refresh table
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private boolean saveNewUser(String fullName, String userType, String contactInfo, 
                              String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // First insert into User table
            String userQuery = "INSERT INTO User (FullName, Contact_Info) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, fullName);
                stmt.setString(2, contactInfo);
                
                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating user failed, no rows affected.");
                }
                
                int userId;
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        userId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating user failed, no ID obtained.");
                    }
                }
                
                // Then insert into specific type table
                String typeQuery = userType.equals("Donor") ?
                    "INSERT INTO Donor (Username, Password, ID) VALUES (?, ?, ?)" :
                    "INSERT INTO Receiver (ID, Username, Password) VALUES (?, ?, ?)";
                
                try (PreparedStatement typeStmt = conn.prepareStatement(typeQuery)) {
                    if (userType.equals("Donor")) {
                        typeStmt.setString(1, username);
                        typeStmt.setString(2, password);
                        typeStmt.setInt(3, userId);
                    } else { // Receiver
                        typeStmt.setInt(1, userId);
                        typeStmt.setString(2, username);
                        typeStmt.setString(3, password);
                    }
                    
                    typeStmt.executeUpdate();
                }
                
                conn.commit();
                return true;
                
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void editUser(int row) {
        int userId = (int) userTable.getValueAt(row, 0);
        String userType = (String) userTable.getValueAt(row, 2);
        
        // Create dialog similar to add user dialog but pre-filled with user data
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit User", true);
        //  Similar to add user dialog but with prefilled data
        // TODO: Implement edit functionality
    }
    
    private void deleteUser(int row) {
        int userId = (int) userTable.getValueAt(row, 0);
        String userType = (String) userTable.getValueAt(row, 2);
        String userName = (String) userTable.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete user: " + userName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                
                try {
                    
                    if (userType.equals("Donor")) {
                        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM Appointment WHERE DonorID = ?")) {
                            stmt.setInt(1, userId);
                            stmt.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM Appointment WHERE ReceiverID = ?")) {
                            stmt.setInt(1, userId);
                            stmt.executeUpdate();
                        }
                    }
                    
                    
                    String typeQuery = userType.equals("Donor") ?
                        "DELETE FROM Donor WHERE DonorID = ?" :
                        "DELETE FROM Receiver WHERE ID = ?";
                    
                    try (PreparedStatement stmt = conn.prepareStatement(typeQuery)) {
                        stmt.setInt(1, userId);
                        stmt.executeUpdate();
                    }
                    
                    
                    try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM User WHERE ID = ?")) {
                        stmt.setInt(1, userId);
                        stmt.executeUpdate();
                    }
                    
                    conn.commit();
                    JOptionPane.showMessageDialog(this,
                        "User deleted successfully",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadUserData(); // Refresh table
                    
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error deleting user: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 