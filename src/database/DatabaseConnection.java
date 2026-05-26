/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author admin
 */
public class DatabaseConnection {
    // ── Configuration — change these to match your MySQL setup ───────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/inventory_db";
    private static final String USERNAME = "root";      // your MySQL username
    private static final String PASSWORD = "";          // your MySQL password
 
    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;
 
    // ── Private constructor (Singleton pattern) ───────────────────────────────
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("Database connected successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }
 
    /** Returns the singleton instance */
    public static DatabaseConnection getInstance() {
        if (instance == null || isConnectionClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
 
    /** Returns the raw JDBC connection */
    public Connection getConnection() {
        return connection;
    }
 
    /** Checks if connection was closed */
    private static boolean isConnectionClosed() {
        try {
            return instance.connection == null || instance.connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }
 
    /** Gracefully close the connection */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
