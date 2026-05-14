package com.srms.backend.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseSingleton {
    private static DatabaseSingleton instance;
    private Connection connection;
    private String url = "jdbc:mysql://localhost:3306/rental_db";
    private String user = "root";
    private String password = "231008882"; // غير الباسوورد

    private DatabaseSingleton() throws SQLException {
        try {
            this.connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new SQLException("Connection Failed: " + e.getMessage());
        }
    }

    public static DatabaseSingleton getInstance() throws SQLException {
        if (instance == null) {
            instance = new DatabaseSingleton();
        } else if (instance.getConnection().isClosed()) {
            instance = new DatabaseSingleton();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}