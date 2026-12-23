  package com.moneywise;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    // Database URL points to your local MySQL and the 'moneywise' database
    private static final String URL = "jdbc:mysql://localhost:3306/moneywise";
    private static final String USER = "root"; 
    private static final String PASSWORD = "Abhi@1234"; // Change this!
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    // A quick test method to check if it connects
    public static void main(String[] args) { 
        try {
            Connection conn = getConnection();
            System.out.println("Database connected successfully!");
            conn.close();
        } catch (SQLException e) {
            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
} 