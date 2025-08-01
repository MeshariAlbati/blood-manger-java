package com.bloodmanager.ui.panels;


import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ManageAppointmentsPanel extends JPanel {
    private JTable appointmentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JTextField searchField;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    
    public ManageAppointmentsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createTopPanel();
        createTable();
        loadAppointmentData();
    }
    
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setOpaque(false);
        
        // Status filter
        statusFilter = new JComboBox<>(new String[]{
            "All Status", "Pending", "Confirmed", "Completed", "Cancelled"
        });
        statusFilter.addActionListener(e -> loadAppointmentData());
        
        // Search field
        searchField = new JTextField(20);
        searchField.putClientProperty("JTextField.placeholderText", "Search by donor or receiver name...");
        
        // Search button
        ModernButton searchBtn = new ModernButton("🔍 Search");
        searchBtn.addActionListener(e -> loadAppointmentData());
        
        // Add new appointment button
        ModernButton addBtn = new ModernButton("➕ Add Appointment");
        addBtn.addActionListener(e -> showAddAppointmentDialog());
        
        topPanel.add(new JLabel("Status:"));
        topPanel.add(statusFilter);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(addBtn);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createTable() {
        tableModel = new DefaultTableModel(
            new Object[]{"ID", "Date", "Donor", "Receiver", "Status", "Actions"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == getColumnCount() - 1;
            }
        };
        
        appointmentTable = new JTable(tableModel);
        appointmentTable.setFillsViewportHeight(true);
        appointmentTable.setRowHeight(35);
        
        // Add action buttons to the table
        appointmentTable.getColumnModel().getColumn(5).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(false);
            
            String status = (String) table.getValueAt(row, 4);
            String receiver = (String) table.getValueAt(row, 3);

            if (status.equals("Pending")) {
                ModernButton approveBtn = new ModernButton("Approve");
                approveBtn.setBackground(new Color(40, 167, 69));
                approveBtn.addActionListener(e -> approveAppointment(row));
                panel.add(approveBtn);
            }
            
            if (receiver == null || receiver.trim().isEmpty()) {
                ModernButton assignBtn = new ModernButton("Assign");
                assignBtn.setBackground(new Color(0, 123, 255));
                assignBtn.addActionListener(e -> assignReceiver(row));
                panel.add(assignBtn);
            }

            if (!status.equals("Cancelled") && !status.equals("Completed")) {
                ModernButton cancelBtn = new ModernButton("Cancel");
                cancelBtn.setBackground(new Color(220, 53, 69));
                cancelBtn.addActionListener(e -> cancelAppointment(row));
                panel.add(cancelBtn);
            }
            
            return panel;
        });

        // Add cell editor to make buttons clickable
        appointmentTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            private final ModernButton approveBtn = new ModernButton("Approve");
            private final ModernButton assignBtn = new ModernButton("Assign");
            private final ModernButton cancelBtn = new ModernButton("Cancel");
            
            {
                approveBtn.setBackground(new Color(40, 167, 69));
                assignBtn.setBackground(new Color(0, 123, 255));
                cancelBtn.setBackground(new Color(220, 53, 69));
                panel.setOpaque(false);
                panel.add(approveBtn);
                panel.add(assignBtn);
                panel.add(cancelBtn);
                
                approveBtn.addActionListener(e -> {
                    fireEditingStopped();
                    approveAppointment(appointmentTable.getSelectedRow());
                });

                assignBtn.addActionListener(e -> {
                    fireEditingStopped();
                    assignReceiver(appointmentTable.getSelectedRow());
                });

                cancelBtn.addActionListener(e -> {
                    fireEditingStopped();
                    cancelAppointment(appointmentTable.getSelectedRow());
                });
            }
            
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                                                       boolean isSelected, int row, int column) {
                String status = (String) table.getValueAt(row, 4);
                String receiver = (String) table.getValueAt(row, 3);
                
                approveBtn.setVisible(status.equals("Pending"));
                assignBtn.setVisible(receiver == null || receiver.trim().isEmpty());
                cancelBtn.setVisible(!status.equals("Cancelled") && !status.equals("Completed"));
                
                return panel;
            }
        });
        
        // Adjust column widths
        appointmentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        appointmentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        appointmentTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        appointmentTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        appointmentTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        appointmentTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        
        JScrollPane scrollPane = new JScrollPane(appointmentTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadAppointmentData() {
        tableModel.setRowCount(0);
        
        String searchText = "%" + searchField.getText() + "%";
        String status = statusFilter.getSelectedItem().toString();
        
        String query = """
            SELECT a.AppointmentID, a.Date, d.DonorID, r.ID as ReceiverID,
                   (SELECT FullName FROM User WHERE ID = d.ID) as DonorName,
                   (SELECT FullName FROM User WHERE ID = r.ID) as ReceiverName,
                   a.Status
            FROM Appointment a
            JOIN Donor d ON a.DonorID = d.DonorID
            LEFT JOIN Receiver r ON a.ReceiverID = r.ID
            WHERE (? = 'All Status' OR a.Status = ?)
            AND (
                (SELECT FullName FROM User WHERE ID = d.ID) LIKE ?
                OR (SELECT FullName FROM User WHERE ID = r.ID) LIKE ?
            )
            ORDER BY a.Date DESC
            """;
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, status);
            stmt.setString(2, status);
            stmt.setString(3, searchText);
            stmt.setString(4, searchText);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("AppointmentID"),
                    dateFormat.format(rs.getTimestamp("Date")),
                    rs.getString("DonorName"),
                    rs.getString("ReceiverName"),
                    rs.getString("Status"),
                    "actions"
                });
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading appointment data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddAppointmentDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Appointment", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Add form fields
        JComboBox<String> donorCombo = new JComboBox<>();
        JComboBox<String> receiverCombo = new JComboBox<>();
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm");
        dateSpinner.setEditor(dateEditor);
        
        // Load donors and receivers
        loadDonors(donorCombo);
        loadReceivers(receiverCombo);
        
        // Add components to form
        formPanel.add(new JLabel("Donor:"), gbc);
        gbc.gridx = 1;
        formPanel.add(donorCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Receiver:"), gbc);
        gbc.gridx = 1;
        formPanel.add(receiverCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Date & Time:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dateSpinner, gbc);
        
        // Add buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ModernButton saveBtn = new ModernButton("Save");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            if (saveNewAppointment(
                donorCombo.getSelectedItem().toString(),
                receiverCombo.getSelectedItem().toString(),
                (Date) dateSpinner.getValue()
            )) {
                dialog.dispose();
                loadAppointmentData();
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
    
    private void loadDonors(JComboBox<String> combo) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT d.DonorID, u.FullName FROM Donor d JOIN User u ON d.ID = u.ID")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combo.addItem(rs.getString("FullName"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadReceivers(JComboBox<String> combo) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT r.ID, u.FullName FROM Receiver r JOIN User u ON r.ID = u.ID")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combo.addItem(rs.getString("FullName"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private boolean saveNewAppointment(String donorName, String receiverName, Date appointmentDate) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get donor ID
            int donorId;
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT d.DonorID FROM Donor d JOIN User u ON d.ID = u.ID WHERE u.FullName = ?")) {
                stmt.setString(1, donorName);
                ResultSet rs = stmt.executeQuery();
                if (!rs.next()) {
                    throw new SQLException("Donor not found");
                }
                donorId = rs.getInt("DonorID");
            }
            
            // Get receiver ID
            int receiverId;
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT r.ID FROM Receiver r JOIN User u ON r.ID = u.ID WHERE u.FullName = ?")) {
                stmt.setString(1, receiverName);
                ResultSet rs = stmt.executeQuery();
                if (!rs.next()) {
                    throw new SQLException("Receiver not found");
                }
                receiverId = rs.getInt("ID");
            }
            
            // Insert new appointment
            String insertQuery = """
                INSERT INTO Appointment (DonorID, ReceiverID, Date, Status)
                VALUES (?, ?, ?, 'Pending')
                """;
            try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                stmt.setInt(1, donorId);
                stmt.setInt(2, receiverId);
                stmt.setTimestamp(3, new Timestamp(appointmentDate.getTime()));
                stmt.executeUpdate();
            }
            
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error saving appointment: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    // Todo: edit appointment
    private void editAppointment(int row) {
        int appointmentId = (int) appointmentTable.getValueAt(row, 0);
        String currentStatus = (String) appointmentTable.getValueAt(row, 4);
        
        String[] options = {"Pending", "Confirmed", "Completed", "Cancelled"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
            "Update appointment status:",
            "Edit Appointment",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            currentStatus);
            
        if (newStatus != null && !newStatus.equals(currentStatus)) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE Appointment SET Status = ? WHERE AppointmentID = ?")) {
                
                stmt.setString(1, newStatus);
                stmt.setInt(2, appointmentId);
                stmt.executeUpdate();
                
                loadAppointmentData();
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error updating appointment: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void cancelAppointment(int row) {
        int appointmentId = (int) appointmentTable.getValueAt(row, 0);
        String donorName = (String) appointmentTable.getValueAt(row, 2);
        String receiverName = (String) appointmentTable.getValueAt(row, 3);
        String appointmentDate = (String) appointmentTable.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel this appointment?\n\n" +
            "Date: " + appointmentDate + "\n" +
            "Donor: " + donorName + "\n" +
            "Receiver: " + receiverName,
            "Cancel Appointment",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE Appointment SET Status = 'Cancelled' WHERE AppointmentID = ?")) {
                    
                    stmt.setInt(1, appointmentId);
                    int affected = stmt.executeUpdate();
                    
                    if (affected > 0) {
                        JOptionPane.showMessageDialog(this,
                            "Appointment cancelled successfully",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        loadAppointmentData();
                    } else {
                        throw new SQLException("No appointment found with ID: " + appointmentId);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error cancelling appointment: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void approveAppointment(int row) {
        int appointmentId = (int) appointmentTable.getValueAt(row, 0);
        String donorName = (String) appointmentTable.getValueAt(row, 2);
        String appointmentDate = (String) appointmentTable.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to approve this appointment?\n\n" +
            "Date: " + appointmentDate + "\n" +
            "Donor: " + donorName,
            "Approve Appointment",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE Appointment SET Status = 'Confirmed' WHERE AppointmentID = ?")) {
                
                stmt.setInt(1, appointmentId);
                int affected = stmt.executeUpdate();
                
                if (affected > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Appointment approved successfully",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadAppointmentData();
                } else {
                    throw new SQLException("No appointment found with ID: " + appointmentId);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error approving appointment: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void assignReceiver(int row) {
        int appointmentId = (int) appointmentTable.getValueAt(row, 0);
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Assign Receiver", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JComboBox<String> receiverCombo = new JComboBox<>();
        loadReceivers(receiverCombo);
        
        formPanel.add(new JLabel("Select Receiver:"), gbc);
        gbc.gridx = 1;
        formPanel.add(receiverCombo, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ModernButton saveBtn = new ModernButton("Save");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                // Get receiver ID
                int receiverId;
                try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT r.ID FROM Receiver r JOIN User u ON r.ID = u.ID WHERE u.FullName = ?")) {
                    stmt.setString(1, receiverCombo.getSelectedItem().toString());
                    ResultSet rs = stmt.executeQuery();
                    if (!rs.next()) {
                        throw new SQLException("Receiver not found");
                    }
                    receiverId = rs.getInt("ID");
                }
                
                // Update appointment with receiver
                try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE Appointment SET ReceiverID = ? WHERE AppointmentID = ?")) {
                    stmt.setInt(1, receiverId);
                    stmt.setInt(2, appointmentId);
                    stmt.executeUpdate();
                }
                
                dialog.dispose();
                loadAppointmentData();
                JOptionPane.showMessageDialog(this,
                    "Receiver assigned successfully",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error assigning receiver: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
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
} 