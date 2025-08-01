package com.bloodmanager.ui.panels;


import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;


public class ReportsPanel extends JPanel {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private JComboBox<String> reportTypeCombo;
    
    public ReportsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createControlPanel();
        createContentPanel();
    }
    
    private void createControlPanel() {
        // Main control panel with FlowLayout
        JPanel controlPanel = new JPanel(new BorderLayout(10, 10));
        controlPanel.setOpaque(false);
        
        // Left panel for filters
        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtersPanel.setOpaque(false);
        
        // Report type selector
        reportTypeCombo = new JComboBox<>(new String[]{
            "Blood Stock Summary",
            "Donation History",
            "Appointment Statistics",
            "Hospital Distribution",
            "Critical Blood Types"
        });
        reportTypeCombo.setPreferredSize(new Dimension(200, 30));
        reportTypeCombo.addActionListener(e -> generateReport());
        
        filtersPanel.add(new JLabel("Report Type:"));
        filtersPanel.add(reportTypeCombo);
        
        // Right panel for action buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonsPanel.setOpaque(false);
        
        // Export button
        ModernButton exportBtn = new ModernButton("📊 Export Report");
        exportBtn.setPreferredSize(new Dimension(150, 35));
        exportBtn.addActionListener(e -> exportReport());
        
        // Print button
        ModernButton printBtn = new ModernButton("🖨️ Print Report");
        printBtn.setPreferredSize(new Dimension(150, 35));
        printBtn.addActionListener(e -> printReport());
        
        buttonsPanel.add(exportBtn);
        buttonsPanel.add(printBtn);
        
        controlPanel.add(filtersPanel, BorderLayout.WEST);
        controlPanel.add(buttonsPanel, BorderLayout.EAST);
        
        // Add a separator
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(230, 230, 230));
        
        // Add components to the main panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(controlPanel, BorderLayout.CENTER);
        topPanel.add(separator, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createContentPanel() {
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        
        // Create table
        tableModel = new DefaultTableModel();
        reportTable = new JTable(tableModel);
        reportTable.setFillsViewportHeight(true);
        reportTable.setRowHeight(30);
        
        JScrollPane scrollPane = new JScrollPane(reportTable);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Generate initial report
        generateReport();
    }
    
    private void generateReport() {
        String reportType = reportTypeCombo.getSelectedItem().toString();
        
        // Clear existing data
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        
        switch (reportType) {
            case "Blood Stock Summary" -> generateBloodStockReport();
            case "Donation History" -> generateDonationReport();
            case "Appointment Statistics" -> generateAppointmentReport();
            case "Hospital Distribution" -> generateHospitalReport();
            case "Critical Blood Types" -> generateCriticalBloodReport();
        }
    }
    
    private void generateBloodStockReport() {
        String[] columns = {"Blood Type", "Total Units", "Hospital Count", "Critical Level"};
        tableModel.setColumnIdentifiers(columns);
        
        String query = """
            SELECT 
                BloodType,
                SUM(Quantity) as TotalUnits,
                COUNT(DISTINCT HospitalID) as HospitalCount,
                CASE WHEN SUM(Quantity) < 5 THEN 'YES' ELSE 'NO' END as CriticalLevel
            FROM Bloodstock
            GROUP BY BloodType
            ORDER BY BloodType
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("BloodType"),
                    rs.getDouble("TotalUnits"),
                    rs.getInt("HospitalCount"),
                    rs.getString("CriticalLevel")
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error generating blood stock report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generateDonationReport() {
        String[] columns = {"Date", "Donor Name", "Blood Type", "Units Donated", "Hospital"};
        tableModel.setColumnIdentifiers(columns);
        
        String query = """
            SELECT 
                a.Date,
                u.FullName as DonorName,
                d.BloodType,
                a.Units,
                h.Name as HospitalName
            FROM Appointment a
            JOIN Donor d ON a.DonorID = d.DonorID
            JOIN User u ON d.ID = u.ID
            JOIN Hospital h ON a.HospitalID = h.HospitalID
            WHERE a.Status = 'Completed'
            ORDER BY a.Date DESC
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    dateFormat.format(rs.getDate("Date")),
                    rs.getString("DonorName"),
                    rs.getString("BloodType"),
                    rs.getDouble("Units"),
                    rs.getString("HospitalName")
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error generating donation report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generateAppointmentReport() {
        String[] columns = {"Status", "Total Count", "Percentage"};
        tableModel.setColumnIdentifiers(columns);
        
        String query = """
            SELECT 
                Status,
                COUNT(*) as Total,
                COUNT(*) * 100.0 / (SELECT COUNT(*) FROM Appointment) as Percentage
            FROM Appointment
            GROUP BY Status
            ORDER BY Total DESC
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("Status"),
                    rs.getInt("Total"),
                    String.format("%.2f%%", rs.getDouble("Percentage"))
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error generating appointment report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generateHospitalReport() {
        String[] columns = {"Hospital", "Total Blood Units", "Types Available", "Last Updated"};
        tableModel.setColumnIdentifiers(columns);
        
        String query = """
            SELECT 
                h.Name as HospitalName,
                SUM(b.Quantity) as TotalUnits,
                COUNT(DISTINCT b.BloodType) as TypesAvailable,
                MAX(b.LastUpdated) as LastUpdated
            FROM Hospital h
            LEFT JOIN Bloodstock b ON h.HospitalID = b.HospitalID
            GROUP BY h.HospitalID, h.Name
            ORDER BY TotalUnits DESC
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("HospitalName"),
                    rs.getDouble("TotalUnits"),
                    rs.getInt("TypesAvailable"),
                    dateFormat.format(rs.getDate("LastUpdated"))
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error generating hospital report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generateCriticalBloodReport() {
        String[] columns = {"Blood Type", "Hospital", "Current Units", "Last Donation Date", "Status"};
        tableModel.setColumnIdentifiers(columns);
        
        String query = """
            SELECT 
                b.BloodType,
                h.Name as HospitalName,
                b.Quantity as CurrentUnits,
                (
                    SELECT MAX(a.Date)
                    FROM Appointment a
                    JOIN Donor d ON a.DonorID = d.DonorID
                    WHERE d.BloodType = b.BloodType
                    AND a.Status = 'Completed'
                    AND a.HospitalID = h.HospitalID
                ) as LastDonation,
                CASE
                    WHEN b.Quantity < 3 THEN 'CRITICAL'
                    WHEN b.Quantity < 5 THEN 'LOW'
                    ELSE 'OK'
                END as Status
            FROM Bloodstock b
            JOIN Hospital h ON b.HospitalID = h.HospitalID
            WHERE b.Quantity < 5
            ORDER BY b.Quantity ASC
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getString("BloodType"),
                    rs.getString("HospitalName"),
                    rs.getDouble("CurrentUnits"),
                    rs.getDate("LastDonation") != null ? dateFormat.format(rs.getDate("LastDonation")) : "Never",
                    rs.getString("Status")
                };
                tableModel.addRow(row);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error generating critical blood report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report");
        fileChooser.setSelectedFile(new java.io.File(reportTypeCombo.getSelectedItem() + ".csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                StringBuilder csv = new StringBuilder();
                
                // Add headers
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    csv.append(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1) {
                        csv.append(",");
                    }
                }
                csv.append("\n");
                
                // Add data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        csv.append(tableModel.getValueAt(i, j));
                        if (j < tableModel.getColumnCount() - 1) {
                            csv.append(",");
                        }
                    }
                    csv.append("\n");
                }
                
                // Write to file
                java.io.FileWriter writer = new java.io.FileWriter(fileChooser.getSelectedFile());
                writer.write(csv.toString());
                writer.close();
                
                JOptionPane.showMessageDialog(this,
                    "Report exported successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error exporting report: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void printReport() {
        try {
            if (!reportTable.print()) {
                JOptionPane.showMessageDialog(this,
                    "User cancelled printing",
                    "Print",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error printing report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
} 