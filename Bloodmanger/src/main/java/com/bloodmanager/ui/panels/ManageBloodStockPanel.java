package com.bloodmanager.ui.panels;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageBloodStockPanel extends JPanel {
    private JTable stockTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> hospitalFilter;
    private JComboBox<String> bloodTypeFilter;
    
    public ManageBloodStockPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createTopPanel();
        createTable();
        createSummaryPanel();
        loadStockData();
    }
    
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setOpaque(false);
        
        // Hospital filter
        hospitalFilter = new JComboBox<>();
        hospitalFilter.addItem("All Hospitals");
        loadHospitals();
        hospitalFilter.addActionListener(e -> loadStockData());
        
        // Blood type filter
        bloodTypeFilter = new JComboBox<>(new String[]{
            "All Types", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        });
        bloodTypeFilter.addActionListener(e -> loadStockData());
        
        // Add new stock button
        ModernButton addBtn = new ModernButton("➕ Add Stock");
        addBtn.addActionListener(e -> showAddStockDialog());
        
        // Update stock button
        ModernButton updateBtn = new ModernButton("🔄 Update Stock");
        updateBtn.addActionListener(e -> showUpdateStockDialog());
        
        topPanel.add(new JLabel("Hospital:"));
        topPanel.add(hospitalFilter);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(new JLabel("Blood Type:"));
        topPanel.add(bloodTypeFilter);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(addBtn);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(updateBtn);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createTable() {
        tableModel = new DefaultTableModel(
            new Object[]{"Hospital", "Blood Type", "Quantity (Units)", "Actions"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == getColumnCount() - 1;
            }
        };
        
        stockTable = new JTable(tableModel);
        stockTable.setFillsViewportHeight(true);
        stockTable.setRowHeight(35);
        
        // Add action buttons to the table
        stockTable.getColumnModel().getColumn(3).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(false);
            
            ModernButton editBtn = new ModernButton("Edit");
            editBtn.addActionListener(e -> editStock(row));
            
            panel.add(editBtn);
            return panel;
        });
        
        // Adjust column widths
        stockTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        stockTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        stockTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        stockTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(stockTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void createSummaryPanel() {
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        summaryPanel.setOpaque(false);
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Add summary cards
        summaryPanel.add(createSummaryCard("Total Blood Units", "0"));
        summaryPanel.add(createSummaryCard("Most Available", "N/A"));
        summaryPanel.add(createSummaryCard("Least Available", "N/A"));
        summaryPanel.add(createSummaryCard("Critical Level", "0 types"));
        
        add(summaryPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createSummaryCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(UIConstants.PRIMARY_COLOR);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void loadHospitals() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT Name FROM Hospital")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                hospitalFilter.addItem(rs.getString("Name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadStockData() {
        tableModel.setRowCount(0);
        
        String query = """
            SELECT h.Name as HospitalName, b.BloodType, b.Quantity
            FROM Bloodstock b
            JOIN Hospital h ON b.HospitalID = h.HospitalID
            WHERE (? = 'All Hospitals' OR h.Name = ?)
            AND (? = 'All Types' OR b.BloodType = ?)
            ORDER BY h.Name, b.BloodType
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            String hospital = hospitalFilter.getSelectedItem().toString();
            String bloodType = bloodTypeFilter.getSelectedItem().toString();
            
            stmt.setString(1, hospital);
            stmt.setString(2, hospital);
            stmt.setString(3, bloodType);
            stmt.setString(4, bloodType);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("HospitalName"),
                    rs.getString("BloodType"),
                    rs.getDouble("Quantity"),
                    "actions"
                });
            }
            
            updateSummary();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading blood stock data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateSummary() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Total blood units
            String totalQuery = "SELECT SUM(Quantity) as Total FROM Bloodstock";
            try (PreparedStatement stmt = conn.prepareStatement(totalQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    double total = rs.getDouble("Total");
                    ((JLabel) ((JPanel) ((JPanel) getComponent(2)).getComponent(0)).getComponent(1))
                        .setText(String.format("%.2f", total));
                }
            }
            
            // Most and least available blood types
            String extremesQuery = """
                SELECT BloodType, SUM(Quantity) as Total
                FROM Bloodstock
                GROUP BY BloodType
                ORDER BY Total DESC
                """;
            try (PreparedStatement stmt = conn.prepareStatement(extremesQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    String mostAvailable = rs.getString("BloodType");
                    double mostQuantity = rs.getDouble("Total");
                    ((JLabel) ((JPanel) ((JPanel) getComponent(2)).getComponent(1)).getComponent(1))
                        .setText(mostAvailable + " (" + String.format("%.2f", mostQuantity) + ")");
                    
                    if (rs.last()) {
                        String leastAvailable = rs.getString("BloodType");
                        double leastQuantity = rs.getDouble("Total");
                        ((JLabel) ((JPanel) ((JPanel) getComponent(2)).getComponent(2)).getComponent(1))
                            .setText(leastAvailable + " (" + String.format("%.2f", leastQuantity) + ")");
                    }
                }
            }
            
            // Critical levels (below 5 units)
            String criticalQuery = """
                SELECT COUNT(DISTINCT BloodType) as Critical
                FROM Bloodstock
                GROUP BY BloodType
                HAVING SUM(Quantity) < 5
                """;
            try (PreparedStatement stmt = conn.prepareStatement(criticalQuery)) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int criticalCount = rs.getInt("Critical");
                    ((JLabel) ((JPanel) ((JPanel) getComponent(2)).getComponent(3)).getComponent(1))
                        .setText(criticalCount + " types");
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showAddStockDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Blood Stock", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Add form fields
        JComboBox<String> hospitalCombo = new JComboBox<>();
        for (int i = 1; i < hospitalFilter.getItemCount(); i++) {
            hospitalCombo.addItem(hospitalFilter.getItemAt(i));
        }
        
        JComboBox<String> bloodTypeCombo = new JComboBox<>(new String[]{
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        });
        
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 1000.0, 0.5));
        
        // Add components to form
        formPanel.add(new JLabel("Hospital:"), gbc);
        gbc.gridx = 1;
        formPanel.add(hospitalCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Blood Type:"), gbc);
        gbc.gridx = 1;
        formPanel.add(bloodTypeCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Quantity (Units):"), gbc);
        gbc.gridx = 1;
        formPanel.add(quantitySpinner, gbc);
        
        // Add buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ModernButton saveBtn = new ModernButton("Save");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            if (saveNewStock(
                hospitalCombo.getSelectedItem().toString(),
                bloodTypeCombo.getSelectedItem().toString(),
                (Double) quantitySpinner.getValue()
            )) {
                dialog.dispose();
                loadStockData();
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
    
    private boolean saveNewStock(String hospitalName, String bloodType, double quantity) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get hospital ID
            int hospitalId;
            try (PreparedStatement stmt = conn.prepareStatement("SELECT HospitalID FROM Hospital WHERE Name = ?")) {
                stmt.setString(1, hospitalName);
                ResultSet rs = stmt.executeQuery();
                if (!rs.next()) {
                    throw new SQLException("Hospital not found");
                }
                hospitalId = rs.getInt("HospitalID");
            }
            
            // Check if blood type already exists for this hospital
            String checkQuery = "SELECT Quantity FROM Bloodstock WHERE HospitalID = ? AND BloodType = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkQuery)) {
                stmt.setInt(1, hospitalId);
                stmt.setString(2, bloodType);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    // Update existing stock
                    String updateQuery = "UPDATE Bloodstock SET Quantity = Quantity + ? WHERE HospitalID = ? AND BloodType = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                        updateStmt.setDouble(1, quantity);
                        updateStmt.setInt(2, hospitalId);
                        updateStmt.setString(3, bloodType);
                        updateStmt.executeUpdate();
                    }
                } else {
                    // Insert new stock
                    String insertQuery = "INSERT INTO Bloodstock (HospitalID, BloodType, Quantity) VALUES (?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                        insertStmt.setInt(1, hospitalId);
                        insertStmt.setString(2, bloodType);
                        insertStmt.setDouble(3, quantity);
                        insertStmt.executeUpdate();
                    }
                }
            }
            
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error saving blood stock: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private void showUpdateStockDialog() {
        int row = stockTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a blood stock entry to update",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String hospitalName = (String) stockTable.getValueAt(row, 0);
        String bloodType = (String) stockTable.getValueAt(row, 1);
        double currentQuantity = (Double) stockTable.getValueAt(row, 2);
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Update Blood Stock", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JLabel hospitalLabel = new JLabel(hospitalName);
        JLabel bloodTypeLabel = new JLabel(bloodType);
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(currentQuantity, 0.0, 1000.0, 0.5));
        
        formPanel.add(new JLabel("Hospital:"), gbc);
        gbc.gridx = 1;
        formPanel.add(hospitalLabel, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Blood Type:"), gbc);
        gbc.gridx = 1;
        formPanel.add(bloodTypeLabel, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("New Quantity (Units):"), gbc);
        gbc.gridx = 1;
        formPanel.add(quantitySpinner, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ModernButton saveBtn = new ModernButton("Save");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            if (updateStock(hospitalName, bloodType, (Double) quantitySpinner.getValue())) {
                dialog.dispose();
                loadStockData();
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
    
    private boolean updateStock(String hospitalName, String bloodType, double newQuantity) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = """
                UPDATE Bloodstock
                SET Quantity = ?
                WHERE HospitalID = (SELECT HospitalID FROM Hospital WHERE Name = ?)
                AND BloodType = ?
                """;
                
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setDouble(1, newQuantity);
                stmt.setString(2, hospitalName);
                stmt.setString(3, bloodType);
                
                int affected = stmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("No stock entry found to update");
                }
                
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error updating blood stock: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private void editStock(int row) {
        showUpdateStockDialog();
    }
} 