package com.ecommerce.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Arevamsi";
    
    private static Connection connection;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("Database connected successfully!");
            } catch (SQLException e) {
                System.err.println("Failed to connect to database: " + e.getMessage());
                throw e;
            }
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
    
    public static void initializeDatabase() {
        try {
            // Connect to MySQL server (without specifying database)
            Connection serverConnection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306", USERNAME, PASSWORD);
            Statement statement = serverConnection.createStatement();
            
            // Create database if it doesn't exist
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS ecommerce_db");
            System.out.println("Database 'ecommerce_db' created or already exists.");
            
            statement.close();
            serverConnection.close();
            
            // Now connect to the specific database and create tables
            Connection dbConnection = getConnection();
            Statement dbStatement = dbConnection.createStatement();
            
            // Create users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "password_hash VARCHAR(255) NOT NULL," +
                "full_name VARCHAR(100)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            dbStatement.executeUpdate(createUsersTable);
            
            // Create user_carts table
            String createCartsTable = "CREATE TABLE IF NOT EXISTS user_carts (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "user_id INT," +
                "product_id INT," +
                "product_name VARCHAR(100) NOT NULL," +
                "product_price DECIMAL(10,2) NOT NULL," +
                "product_category VARCHAR(50)," +
                "quantity INT NOT NULL DEFAULT 1," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "UNIQUE KEY unique_user_product (user_id, product_id)" +
                ")";
            dbStatement.executeUpdate(createCartsTable);
            
            // Create orders table
            String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "user_id INT," +
                "total_amount DECIMAL(10,2) NOT NULL," +
                "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "status VARCHAR(20) DEFAULT 'PENDING'," +
                "FOREIGN KEY (user_id) REFERENCES users(id)" +
                ")";
            dbStatement.executeUpdate(createOrdersTable);
            
            // Create order_items table
            String createOrderItemsTable = "CREATE TABLE IF NOT EXISTS order_items (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "order_id INT," +
                "product_id INT," +
                "product_name VARCHAR(100) NOT NULL," +
                "product_price DECIMAL(10,2) NOT NULL," +
                "quantity INT NOT NULL," +
                "subtotal DECIMAL(10,2) NOT NULL," +
                "FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE" +
                ")";
            dbStatement.executeUpdate(createOrderItemsTable);
            
            System.out.println("All database tables created successfully!");
            
            dbStatement.close();
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
    
    public static boolean testConnection() {
        try {
            getConnection();
            return true;
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}
