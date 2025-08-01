package com.bloodmanager.data;

import java.sql.*;

public class UserManager {
    
    public static boolean authenticate(String username, String password, String role) {
        String query = "";
        
        switch (role) {
            case "Admin" -> query = "SELECT * FROM Admin WHERE Username = ? AND Password = ?";
            case "Donor" -> query = "SELECT * FROM Donor WHERE Username = ? AND Password = ?";
            case "Receiver" -> query = "SELECT * FROM Receiver WHERE Username = ? AND Password = ?";
            default -> throw new IllegalArgumentException("Invalid role: " + role);
        }
        
        System.out.println("Authenticating user - Username: " + username + ", Role: " + role);
        System.out.println("Using query: " + query);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            System.out.println("Executing query with parameters - Username: " + username + ", Password: " + password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean hasResult = rs.next();
                System.out.println("Authentication result: " + (hasResult ? "Success" : "Failed"));
                return hasResult;
            }
            
        } catch (SQLException e) {
            System.out.println("SQL Error during authentication: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean registerUser(String username, String password, String fullName, String role,
                                     String bloodType, String address, String weight, String height,
                                     String medicalCondition) {
        // For checking
        if (isUsernameExists(username, role)) {
            System.out.println("Username already exists: " + username);
            return false;
        }
        
        // Inserting
        String userQuery = "INSERT INTO User (ID, FullName, Date_of_Birth, Contact_Info) VALUES ((SELECT COALESCE(MAX(ID), 0) + 1 FROM User AS u), ?, CURDATE(), ?)";
        int userId = -1;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                // available ID
                try (PreparedStatement idStmt = conn.prepareStatement("SELECT COALESCE(MAX(ID), 0) + 1 FROM User")) {
                    ResultSet rs = idStmt.executeQuery();
                    if (rs.next()) {
                        userId = rs.getInt(1);
                    } else {
                        throw new SQLException("Failed to get next available ID");
                    }
                }
                
                //  insert into User table with the obtained ID
                try (PreparedStatement stmt = conn.prepareStatement(userQuery)) {
                    stmt.setString(1, fullName);
                    stmt.setString(2, ""); //  contact info i
                    
                    int affectedRows = stmt.executeUpdate();
                    
                    if (affectedRows == 0) {
                        throw new SQLException("Creating user failed, no rows affected.");
                    }
                }
                
                //  insert into role specific table with additional fields
                String roleQuery = switch (role) {
                    case "Donor" -> """
                        INSERT INTO Donor (Username, Password, ID, BloodType, Weight, Height, Address)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;
                    case "Receiver" -> """
                        INSERT INTO Receiver (ID, Username, Password, BloodType, Address, MedicalCondition)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;
                    default -> throw new IllegalArgumentException("Invalid role for registration: " + role);
                };
                
                try (PreparedStatement roleStmt = conn.prepareStatement(roleQuery)) {
                    if (role.equals("Donor")) {
                        roleStmt.setString(1, username);
                        roleStmt.setString(2, password);
                        roleStmt.setInt(3, userId);
                        roleStmt.setString(4, bloodType);
                        roleStmt.setDouble(5, Double.parseDouble(weight));
                        roleStmt.setDouble(6, Double.parseDouble(height));
                        roleStmt.setString(7, address);
                    } else { // Receiver
                        roleStmt.setInt(1, userId);
                        roleStmt.setString(2, username);
                        roleStmt.setString(3, password);
                        roleStmt.setString(4, bloodType);
                        roleStmt.setString(5, address);
                        roleStmt.setString(6, medicalCondition);
                    }
                    
                    roleStmt.executeUpdate();
                }
                
                conn.commit();
                System.out.println("User registered successfully with ID: " + userId);
                return true;
                
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Error during registration: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
            
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private static boolean isUsernameExists(String username, String role) {
        String query = switch (role) {
            case "Donor" -> "SELECT Username FROM Donor WHERE Username = ?";
            case "Receiver" -> "SELECT Username FROM Receiver WHERE Username = ?";
            case "Admin" -> "SELECT Username FROM Admin WHERE Username = ?";
            default -> throw new IllegalArgumentException("Invalid role: " + role);
        };
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            System.out.println("Error checking username existence: " + e.getMessage());
            e.printStackTrace();
            return false; // assuming username now exsist
        }
    }
    
    public static void deleteUser(int userId) {
        String query = "DELETE FROM User WHERE ID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
} 