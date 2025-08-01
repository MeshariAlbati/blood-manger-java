package com.bloodmanager.ui.panels;

import com.bloodmanager.constants.UIConstants;
import com.bloodmanager.data.DatabaseConnection;
import com.bloodmanager.ui.MainFrame;
import com.bloodmanager.ui.components.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;


public class DonorDashboard extends JPanel {
    private final MainFrame mainFrame;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private DefaultTableModel appointmentTableModel;
    private DefaultTableModel donationHistoryTableModel;
    private Timer refreshTimer;
    private final int donorId;
    private JPanel bloodTypeCard;
    private JPanel totalDonationsCard;
    private JPanel lastDonationCard;
    private JPanel nextAppointmentCard;

    public DonorDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        System.out.println("Creating DonorDashboard for user: " + mainFrame.getCurrentUser());
        this.donorId = getDonorId(mainFrame.getCurrentUser());
        System.out.println("Retrieved donorId: " + this.donorId);
        
        if (this.donorId == -1) {
            JOptionPane.showMessageDialog(this,
                "Error: Could not find donor information for user: " + mainFrame.getCurrentUser(),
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
    
    private int getDonorId(String username) {
        System.out.println("Getting donor ID for username: " + username);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 """
                 SELECT DonorID 
                 FROM Donor 
                 WHERE Username = ?
                 """)) {
            stmt.setString(1, username);
            System.out.println("Executing query: " + stmt.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("DonorID");
                System.out.println("Found donor ID: " + id);
                return id;
            }
            System.out.println("No donor found with username: " + username);
        } catch (SQLException e) {
            System.out.println("SQL Error getting donor ID: " + e.getMessage());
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
        totalDonationsCard = createStatCard("Total Donations", "Loading...", "📊");
        lastDonationCard = createStatCard("Last Donation", "Loading...", "📅");
        nextAppointmentCard = createStatCard("Next Appointment", "Loading...", "⏰");

        statsPanel.add(bloodTypeCard);
        statsPanel.add(totalDonationsCard);
        statsPanel.add(lastDonationCard);
        statsPanel.add(nextAppointmentCard);

        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // Create tabbed pane for appointments and donation history
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Appointments table
        JPanel appointmentsPanel = new JPanel(new BorderLayout(10, 10));
        appointmentsPanel.setOpaque(false);
        appointmentTableModel = new DefaultTableModel(
            new Object[]{"Date", "Hospital", "Status", "Actions"}, 0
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
        TableColumn actionColumn = appointmentsTable.getColumnModel().getColumn(3);
        actionColumn.setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(false);

            String status = (String) table.getValueAt(row, 2);
            if (status.equals("Pending")) {
                ModernButton cancelBtn = new ModernButton("Cancel");
                cancelBtn.setBackground(new Color(220, 53, 69));
                cancelBtn.addActionListener(e -> cancelAppointment(row));
                panel.add(cancelBtn);
            }

            return panel;
        });

        // Add cell editor for action buttons
        actionColumn.setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JPanel panel;
            private ModernButton cancelBtn;

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
                panel.setOpaque(false);

                String status = (String) table.getValueAt(row, 2);
                if (status.equals("Pending")) {
                    cancelBtn = new ModernButton("Cancel");
                    cancelBtn.setBackground(new Color(220, 53, 69));
                    cancelBtn.addActionListener(e -> {
                        cancelAppointment(row);
                        fireEditingStopped();
                    });
                    panel.add(cancelBtn);
                }

                return panel;
            }

            @Override
            public Object getCellEditorValue() {
                return "actions";
            }

            @Override
            public boolean stopCellEditing() {
                return super.stopCellEditing();
            }
        });

        // Add new appointment button
        JPanel appointmentButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        appointmentButtonPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        appointmentButtonPanel.setOpaque(false);
        ModernButton newAppointmentBtn = new ModernButton("Schedule New Appointment");
        newAppointmentBtn.setPreferredSize(new Dimension(200, 35));
        newAppointmentBtn.addActionListener(e -> scheduleNewAppointment());
        appointmentButtonPanel.add(newAppointmentBtn);

        appointmentsPanel.add(appointmentButtonPanel, BorderLayout.NORTH);
        appointmentsPanel.add(new JScrollPane(appointmentsTable), BorderLayout.CENTER);

        // Donation history table
        JPanel historyPanel = new JPanel(new BorderLayout(10, 10));
        historyPanel.setOpaque(false);
        donationHistoryTableModel = new DefaultTableModel(
            new Object[]{"Date", "Hospital", "Units Donated", "Blood Type"}, 0
        );
        JTable historyTable = new JTable(donationHistoryTableModel);
        historyTable.setFillsViewportHeight(true);
        historyTable.setRowHeight(35);

        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        tabbedPane.addTab("Upcoming Appointments", appointmentsPanel);
        tabbedPane.addTab("Donation History", historyPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String value, String emoji) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Icon
        JLabel iconLabel = new JLabel(emoji);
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
            // Update donor info
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT BloodType FROM Donor WHERE DonorID = ?")) {
                stmt.setInt(1, donorId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    updateStatCard(bloodTypeCard, rs.getString("BloodType"));
                }
            }

            // Update total donations
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT COUNT(*) as total FROM Donation WHERE DonorID = ?")) {
                stmt.setInt(1, donorId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    updateStatCard(totalDonationsCard, String.valueOf(rs.getInt("total")));
                }
            }

            // Update last donation
            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT MAX(Date) as lastDate FROM Donation WHERE DonorID = ?")) {
                stmt.setInt(1, donorId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Date lastDate = rs.getDate("lastDate");
                    updateStatCard(lastDonationCard, lastDate != null ? dateFormat.format(lastDate) : "No donations yet");
                }
            }

            // Update next appointment
            try (PreparedStatement stmt = conn.prepareStatement(
                """
                SELECT MIN(Date) as nextDate 
                FROM Appointment 
                WHERE DonorID = ? 
                AND Status = 'Pending' 
                AND Date > CURRENT_TIMESTAMP
                """)) {
                stmt.setInt(1, donorId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Date nextDate = rs.getTimestamp("nextDate");
                    updateStatCard(nextAppointmentCard, nextDate != null ? dateFormat.format(nextDate) : "No upcoming appointments");
                }
            }

            // Update appointments table
            updateAppointmentsTable(conn);

            // Update donation history table
            updateDonationHistoryTable(conn);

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
            SELECT a.AppointmentID, a.Date, h.Name as HospitalName, a.Status
            FROM Appointment a
            LEFT JOIN Hospital h ON a.HospitalID = h.HospitalID
            WHERE a.DonorID = ? AND a.Date >= CURRENT_DATE()
            ORDER BY a.Date ASC
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, donorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                appointmentTableModel.addRow(new Object[]{
                    dateFormat.format(rs.getTimestamp("Date")),
                    rs.getString("HospitalName"),
                    rs.getString("Status"),
                    "actions"
                });
            }
        }
    }

    private void updateDonationHistoryTable(Connection conn) throws SQLException {
        donationHistoryTableModel.setRowCount(0);
        
        String query = """
            SELECT d.Date, h.Name as HospitalName, d.Quantity, dr.BloodType
            FROM Donation d
            LEFT JOIN Hospital h ON d.HospitalID = h.HospitalID
            LEFT JOIN Donor dr ON d.DonorID = dr.DonorID
            WHERE d.DonorID = ?
            ORDER BY d.Date DESC
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, donorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                donationHistoryTableModel.addRow(new Object[]{
                    dateFormat.format(rs.getTimestamp("Date")),
                    rs.getString("HospitalName"),
                    rs.getDouble("Quantity"),
                    rs.getString("BloodType")
                });
            }
        }
    }

    private void scheduleNewAppointment() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Schedule New Appointment", true);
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
        ModernButton saveBtn = new ModernButton("Schedule");
        ModernButton cancelBtn = new ModernButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            if (saveNewAppointment(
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

    private boolean saveNewAppointment(String hospitalName, Date appointmentDate) {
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
                
                // Check for existing appointments at the same time
                try (PreparedStatement stmt = conn.prepareStatement(
                    """
                    SELECT COUNT(*) as count 
                    FROM Appointment a
                    WHERE a.HospitalID = ? 
                    AND a.Date = ? 
                    AND a.Status != 'Cancelled'
                    """)) {
                    stmt.setInt(1, hospitalId);
                    stmt.setTimestamp(2, new Timestamp(appointmentDate.getTime()));
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next() && rs.getInt("count") > 0) {
                        throw new SQLException("An appointment already exists at this time");
                    }
                }
                
                // Insert new appointment
                try (PreparedStatement stmt = conn.prepareStatement(
                    """
                    INSERT INTO Appointment 
                    (DonorID, HospitalID, Date, Status, ReceiverID) 
                    VALUES (?, ?, ?, 'Pending', NULL)
                    """)) {
                    stmt.setInt(1, donorId);
                    stmt.setInt(2, hospitalId);
                    stmt.setTimestamp(3, new Timestamp(appointmentDate.getTime()));
                    stmt.executeUpdate();
                }
                
                conn.commit(); // Commit transaction
                JOptionPane.showMessageDialog(this,
                    "Appointment scheduled successfully!",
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
                case "An appointment already exists at this time" -> "This time slot is already booked. Please select another time.";
                default -> "Error saving appointment: " + e.getMessage();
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
            "Are you sure you want to cancel this appointment?\nDate: " + appointmentDate + "\nHospital: " + hospital,
            "Cancel Appointment",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                     """
                     UPDATE Appointment 
                     SET Status = 'Cancelled' 
                     WHERE DonorID = ? 
                     AND Date = ? 
                     AND HospitalID = (SELECT HospitalID FROM Hospital WHERE Name = ?)
                     """)) {
                
                stmt.setInt(1, donorId);
                stmt.setTimestamp(2, new Timestamp(dateFormat.parse(appointmentDate).getTime()));
                stmt.setString(3, hospital);
                stmt.executeUpdate();
                
                updateDashboardData();
                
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