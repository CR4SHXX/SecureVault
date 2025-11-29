package com.securevault.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import com.securevault.exception.CustomExceptions.DatabaseConnectionException;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private String url = "jdbc:mysql://localhost:3306/securevalut_db";
    private String username = "root";
    private String password = "dadababa"; // Default empty, user might need to change

    private DatabaseConnection() throws DatabaseConnectionException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException | SQLException e) {
            throw new DatabaseConnectionException("Failed to connect to database: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance() throws DatabaseConnectionException {
        if (instance == null) {
            instance = new DatabaseConnection();
        } else {
            try {
                if (instance.getConnection().isClosed()) {
                    instance = new DatabaseConnection();
                }
            } catch (SQLException e) {
                instance = new DatabaseConnection();
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
