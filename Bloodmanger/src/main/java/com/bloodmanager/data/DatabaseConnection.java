package com.bloodmanager.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static String host = "localhost";
    private static int port = 3306;
    private static String database = "BloodManger";
    private static String username = "root";
    private static String password = "Ww1420ww";
    
    public static void updateConnectionSettings(String newHost, int newPort, String newDatabase, String newUsername, String newPassword) {
        host = newHost;
        port = newPort;
        database = newDatabase;
        username = newUsername;
        password = newPassword;
    }
    
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = String.format("jdbc:mysql://%s:%d/%s", host, port, database);
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found.", e);
        }
    }
} 