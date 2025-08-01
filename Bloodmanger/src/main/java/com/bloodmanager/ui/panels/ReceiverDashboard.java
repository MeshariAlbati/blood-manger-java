package com.bloodmanager.ui.panels;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.MainFrame;
import com.bloodmanager.ui.components.ModernButton;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.table.DefaultTableModel;

public class ReceiverDashboard extends JPanel {
    private final MainFrame mainFrame;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private DefaultTableModel appointmentTableModel;
    private DefaultTableModel requestHistoryTableModel;
    private Timer refreshTimer;
    private final int receiverId;
    private JPanel bloodTypeCard;
    private JPanel totalRequestsCard;
    private JPanel lastRequestCard;
    private JPanel nextAppointmentCard;

    public ReceiverDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        System.out.println("Creating ReceiverDashboard for user: " + mainFrame.getCurrentUser());
        this.receiverId = getReceiverId(mainFrame.getCurrentUser());
        System.out.println("Retrieved receiverId: " + this.receiverId);
        
        if (this.receiverId == -1) {
            JOptionPane.showMessageDialog(this,
                "Error: Could not find receiver information for user: " + mainFrame.getCurrentUser(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        createHeader();
        createMainContent();
        
        // Start auto-refresh timer (every 30 seconds)
        refreshTimer = new Timer(30000, e -> updateDashboardData());
        refreshTimer.start();
        
        // Initial data load
        updateDashboardData();
    }
    
    @Override
    public void removeNotify() {
        super.removeNotify();
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
    
    private int getReceiverId(String username) {
        System.out.println("Getting receiver ID for username: " + username);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 """
                 SELECT ID 
                 FROM Receiver 
                 WHERE Username = ?
                 """)) {
            stmt.setString(1, username);
            System.out.println("Executing query: " + stmt.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("ID");
                System.out.println("Found receiver ID: " + id);
                return id;
            }
            System.out.println("No receiver found with username: " + username);
        } catch (SQLException e) {
            System.out.println("SQL Error getting receiver ID: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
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
        ModernButton logoutBtn = new ModernButton("Logout");
        logoutBtn.addActionListener(e -> mainFrame.logout());

        headerPanel.add(profilePanel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void createMainContent() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setOpaque(false);

        // Create statistics cards panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);

        // Add statistics cards
        bloodTypeCard = createStatCard("Blood Type", "Loading...", "🩸");
        totalRequestsCard = createStatCard("Total Requests", "Loading...", "📊");
        lastRequestCard = createStatCard("Last Request", "Loading...", "📅");
        nextAppointmentCard = createStatCard("Next Appointment", "Loading...", "⏰");

        statsPanel.add(bloodTypeCard);
        statsPanel.add(totalRequestsCard);
        statsPanel.add(lastRequestCard);
        statsPanel.add(nextAppointmentCard);

        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // Create tabbed pane for appointments and donation history
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Appointments table
        JPanel appointmentsPanel = new JPanel(new BorderLayout(10, 10));
        appointmentsPanel.setOpaque(false);
        appointmentTableModel = new DefaultTableModel(
            new Object[]{"Date", "Hospital", "Donor", "Status", "Actions"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == getColumnCount() - 1;
            }
        };
        JTable appointmentsTable = new JTable(appointmentTableModel);
        appointmentsTable.setFillsViewportHeight(true);
        appointmentsTable.setRowHeight(35);

        // Add action buttons to appointments table
        appointmentsTable.getColumnModel().getColumn(4).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(false);

            String status = (String) table.getValueAt(row, 3);
            if (status.equals("Pending")) {
                ModernButton cancelBtn = new ModernButton("Cancel");
                cancelBtn.setBackground(new Color(220, 53, 69));
                cancelBtn.addActionListener(e -> cancelAppointment(row));
                panel.add(cancelBtn);
            }

            return panel;
        });

        // Add new appointment button
        JPanel appointmentButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        appointmentButtonPanel.setOpaque(false);
        ModernButton newRequestBtn = new ModernButton("Request Blood");
        newRequestBtn.addActionListener(e -> requestBlood());
        appointmentButtonPanel.add(newRequestBtn);

        appointmentsPanel.add(appointmentButtonPanel, BorderLayout.NORTH);
        appointmentsPanel.add(new JScrollPane(appointmentsTable), BorderLayout.CENTER);

        // Request history table
        JPanel historyPanel = new JPanel(new BorderLayout(10, 10));
        historyPanel.setOpaque(false);
        requestHistoryTableModel = new DefaultTableModel(
            new Object[]{"Date", "Hospital", "Blood Type", "Status"}, 0
        );
        JTable historyTable = new JTable(requestHistoryTableModel);
        historyTable.setFillsViewportHeight(true);
        historyTable.setRowHeight(35);

        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        tabbedPane.addTab("Upcoming Appointments", appointmentsPanel);
        tabbedPane.addTab("Request History", historyPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value, String iconText) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Icon
        JLabel iconLabel = new JLabel(iconText);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        card.add(iconLabel, BorderLayout.WEST);

        // Content Panel
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        contentPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(100, 100, 100));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(new Color(51, 51, 51));

        contentPanel.add(titleLabel);
        contentPanel.add(valueLabel);
        card.add(contentPanel, BorderLayout.CENTER);

        return card;
    }

    private void updateStatCard(JPanel card, String newValue) {
        // Update the value label in the content panel
        JPanel contentPanel = (JPanel) ((BorderLayout) card.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        JLabel valueLabel = (JLabel) contentPanel.getComponent(1);
        valueLabel.setText(newValue);
    }

    private void updateDashboardData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Update receiver info
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT BloodType FROM Receiver WHERE ID = ?")) {
                stmt.setInt(1, receiverId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    updateStatCard(bloodTypeCard, rs.getString("BloodType"));
                }
            }

            // Update total requests/appointments
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT COUNT(*) as total FROM Appointment WHERE ReceiverID = ?")) {
                stmt.setInt(1, receiverId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    updateStatCard(totalRequestsCard, String.valueOf(rs.getInt("total")));
                }
            }

            // Update last request
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT MAX(Date) as lastDate FROM Appointment WHERE ReceiverID = ?")) {
                stmt.setInt(1, receiverId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Date lastDate = rs.getDate("lastDate");
                    updateStatCard(lastRequestCard, lastDate != null ? dateFormat.format(lastDate) : "No requests yet");
                }
            }

            // Update next appointment
            try (PreparedStatement stmt = conn.prepareStatement(
                """
                SELECT MIN(Date) as nextDate 
                FROM Appointment 
                WHERE ReceiverID = ? 
                AND Status = 'Pending' 
                AND Date > CURRENT_TIMESTAMP
                """)) {
                stmt.setInt(1, receiverId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Date nextDate = rs.getTimestamp("nextDate");
                    updateStatCard(nextAppointmentCard, nextDate != null ? dateFormat.format(nextDate) : "No upcoming appointments");
                }
            }

            // Update appointments table
            updateAppointmentsTable(conn);

            // Update request history table
            updateRequestHistoryTable(conn);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error updating dashboard data: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAppointmentsTable(Connection conn) throws SQLException {
        appointmentTableModel.setRowCount(0);
        
        String query = """
            SELECT a.AppointmentID, a.Date, h.Name as HospitalName, 
                   (SELECT u.FullName FROM User u JOIN Donor d ON u.ID = d.ID WHERE d.DonorID = a.DonorID) as DonorName,
                   a.Status
            FROM Appointment a
            LEFT JOIN Hospital h ON a.HospitalID = h.HospitalID
            WHERE a.ReceiverID = ? AND a.Date >= CURRENT_DATE()
            ORDER BY a.Date ASC
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, receiverId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                appointmentTableModel.addRow(new Object[]{
                    dateFormat.format(rs.getTimestamp("Date")),
                    rs.getString("HospitalName"),
                    rs.getString("DonorName"),
                    rs.getString("Status"),
                    "actions"
                });
            }
        }
    }

    private void updateRequestHistoryTable(Connection conn) throws SQLException {
        requestHistoryTableModel.setRowCount(0);
        
        String query = """
            SELECT a.Date, h.Name as HospitalName, r.BloodType, a.Status
            FROM Appointment a
            LEFT JOIN Hospital h ON a.HospitalID = h.HospitalID
            LEFT JOIN Receiver r ON a.ReceiverID = r.ID
            WHERE a.ReceiverID = ?
            ORDER BY a.Date DESC
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, receiverId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                requestHistoryTableModel.addRow(new Object[]{
                    dateFormat.format(rs.getTimestamp("Date")),
                    rs.getString("HospitalName"),
                    rs.getString("BloodType"),
                    rs.getString("Status")
                });
            }
        }
    }

    private void requestBlood() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Request Blood", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Hospital selection
        JComboBox<String> hospitalCombo = new JComboBox<>();
        loadHospitals(hospitalCombo);
        
        // Date and time selection
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd HH:mm");
        dateSpinner.setEditor(dateEditor);
        
        // Add components to form
        formPanel.add(new JLabel("Hospital:"), gbc);
        gbc.gridx = 1;
        formPanel.add(hospitalCombo, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Date & Time:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dateSpinner, gbc);
        
        // Add buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ModernButton saveBtn = new ModernButton("Request");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            if (saveNewRequest(
                hospitalCombo.getSelectedItem().toString(),
                (Date) dateSpinner.getValue()
            )) {
                dialog.dispose();
                updateDashboardData();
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

    private void loadHospitals(JComboBox<String> combo) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT Name FROM Hospital")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combo.addItem(rs.getString("Name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean saveNewRequest(String hospitalName, Date appointmentDate) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction
            try {
                // Get hospital ID
                int hospitalId;
                try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT HospitalID FROM Hospital WHERE Name = ?")) {
                    stmt.setString(1, hospitalName);
                    ResultSet rs = stmt.executeQuery();
                    if (!rs.next()) {
                        throw new SQLException("Hospital not found");
                    }
                    hospitalId = rs.getInt("HospitalID");
                }
                
                // Validate the appointment date is in the future
                if (appointmentDate.before(new Date())) {
                    throw new SQLException("Appointment date must be in the future");
                }
                
                // Insert new appointment/request (without a donor assigned yet)
                try (PreparedStatement stmt = conn.prepareStatement(
                    """
                    INSERT INTO Appointment 
                    (ReceiverID, HospitalID, Date, Status, DonorID) 
                    VALUES (?, ?, ?, 'Pending', NULL)
                    """)) {
                    stmt.setInt(1, receiverId);
                    stmt.setInt(2, hospitalId);
                    stmt.setTimestamp(3, new Timestamp(appointmentDate.getTime()));
                    stmt.executeUpdate();
                }
                
                conn.commit(); // Commit transaction
                JOptionPane.showMessageDialog(this,
                    "Blood request submitted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                return true;
                
            } catch (SQLException e) {
                conn.rollback(); // Rollback on error
                throw e; // Re-throw for outer catch block
            }
        } catch (SQLException e) {
            e.printStackTrace();
            String errorMessage = switch (e.getMessage()) {
                case "Hospital not found" -> "Selected hospital no longer exists.";
                case "Appointment date must be in the future" -> "Please select a future date for the appointment.";
                default -> "Error saving request: " + e.getMessage();
            };
            JOptionPane.showMessageDialog(this,
                errorMessage,
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private void cancelAppointment(int row) {
        String appointmentDate = (String) appointmentTableModel.getValueAt(row, 0);
        String hospital = (String) appointmentTableModel.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel the appointment at " + hospital + " on " + appointmentDate + "?",
            "Cancel Appointment",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                // Find the appointment by date, hospital, and receiver
                String query = """
                    UPDATE Appointment 
                    SET Status = 'Cancelled' 
                    WHERE ReceiverID = ? 
                    AND Date = ? 
                    AND HospitalID = (SELECT HospitalID FROM Hospital WHERE Name = ?)
                    """;
                    
                try (PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setInt(1, receiverId);
                    stmt.setTimestamp(2, new Timestamp(dateFormat.parse(appointmentDate).getTime()));
                    stmt.setString(3, hospital);
                    
                    int updated = stmt.executeUpdate();
                    if (updated > 0) {
                        JOptionPane.showMessageDialog(this,
                            "Appointment cancelled successfully",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                            
                        updateDashboardData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Could not find the appointment to cancel",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Error cancelling appointment: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 