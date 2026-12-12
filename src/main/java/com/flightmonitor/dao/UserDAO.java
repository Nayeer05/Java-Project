package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;

/** Data-access object for the {@code users} table. All queries use PreparedStatement. */
public class UserDAO {

    public User insert(User user) throws DatabaseException {
        String sql = "INSERT INTO users (username, password_hash, created_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getCreatedAt().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert user: " + user.getUsername(), e);
        }
    }

    public Optional<User> findByUsername(String username) throws DatabaseException {
        String sql = "SELECT id, username, password_hash, created_at FROM users WHERE username = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to look up user: " + username, e);
        }
    }

    public boolean existsByUsername(String username) throws DatabaseException {
        return findByUsername(username).isPresent();
    }

    /** Deletes a user account. All of their search_history and monitored_flights rows
     *  (and, transitively, fare_history/price_alerts under those) are removed automatically
     *  via ON DELETE CASCADE, since those foreign keys reference users.id or monitored_flights.id. */
    public void delete(int userId) throws DatabaseException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete user id=" + userId, e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                LocalDateTime.parse(rs.getString("created_at"))
        );
    }
}
