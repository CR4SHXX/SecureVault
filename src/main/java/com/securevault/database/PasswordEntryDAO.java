package com.securevault.database;

import com.securevault.model.PasswordEntry;
import com.securevault.exception.CustomExceptions.DatabaseConnectionException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PasswordEntryDAO {

    public List<PasswordEntry> getAllByUser(int userId) throws DatabaseConnectionException {
        List<PasswordEntry> list = new ArrayList<>();
        String query = "SELECT * FROM password_entries WHERE user_id = ? ORDER BY site_name ASC";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                list.add(new PasswordEntry(
                    rs.getInt("entry_id"),
                    rs.getInt("user_id"),
                    rs.getString("site_name"),
                    rs.getString("email_username"),
                    rs.getString("password"),
                    rs.getInt("strength_score")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database error: " + e.getMessage());
        }
        return list;
    }

    public void insert(PasswordEntry entry) throws DatabaseConnectionException {
        String query = "INSERT INTO password_entries (user_id, site_name, email_username, password, strength_score) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, entry.getUserId());
            stmt.setString(2, entry.getSiteName());
            stmt.setString(3, entry.getEmailUsername());
            stmt.setString(4, entry.getPassword());
            stmt.setInt(5, entry.getStrengthScore());
            stmt.executeUpdate();
            
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                entry.setEntryId(generatedKeys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database error: " + e.getMessage());
        }
    }

    public void update(PasswordEntry entry) throws DatabaseConnectionException {
        String query = "UPDATE password_entries SET site_name=?, email_username=?, password=?, strength_score=? WHERE entry_id=?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, entry.getSiteName());
            stmt.setString(2, entry.getEmailUsername());
            stmt.setString(3, entry.getPassword());
            stmt.setInt(4, entry.getStrengthScore());
            stmt.setInt(5, entry.getEntryId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database error: " + e.getMessage());
        }
    }

    public void delete(int entryId) throws DatabaseConnectionException {
        String query = "DELETE FROM password_entries WHERE entry_id=?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, entryId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database error: " + e.getMessage());
        }
    }
}
