package com.securevault.database;

import com.securevault.model.User;
import com.securevault.exception.CustomExceptions.*;
import java.sql.*;

public class UserDAO {
    
    public User login(String username, String password) throws UserNotFoundException, InvalidPasswordException, DatabaseConnectionException {
        String query = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                if (storedPassword.equals(password)) {
                    return new User(rs.getInt("user_id"), rs.getString("username"), storedPassword);
                } else {
                    throw new InvalidPasswordException("Invalid password");
                }
            } else {
                throw new UserNotFoundException("User not found");
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database error: " + e.getMessage());
        }
    }

    public void register(User user) throws DuplicateUsernameException, DatabaseConnectionException {
        String query = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.executeUpdate();
            
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                user.setUserId(generatedKeys.getInt(1));
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateUsernameException("Username already exists");
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database error: " + e.getMessage());
        }
    }
}
