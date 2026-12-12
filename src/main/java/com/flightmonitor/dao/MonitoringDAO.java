package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.MonitoredFlight;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for the {@code monitored_flights} table. */
public class MonitoringDAO {

    public MonitoredFlight insert(MonitoredFlight mf) throws DatabaseException {
        String sql = "INSERT INTO monitored_flights (user_id, flight_id, created_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, mf.getUserId());
            ps.setInt(2, mf.getFlightId());
            ps.setString(3, mf.getCreatedAt().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new MonitoredFlight(keys.getInt(1), mf.getUserId(), mf.getFlightId(), mf.getCreatedAt());
                }
            }
            return mf;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert monitored flight", e);
        }
    }

    public List<MonitoredFlight> findByUser(int userId) throws DatabaseException {
        String sql = "SELECT * FROM monitored_flights WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<MonitoredFlight> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch monitored flights for userId=" + userId, e);
        }
    }

    public int countByUser(int userId) throws DatabaseException {
        String sql = "SELECT COUNT(*) AS cnt FROM monitored_flights WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("cnt") : 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count monitored flights for userId=" + userId, e);
        }
    }

    /** Deletes a monitored flight, scoped to userId so a user can never delete someone else's row.
     *  fare_history and price_alerts rows for it are removed automatically via ON DELETE CASCADE. */
    public void delete(int monitoredFlightId, int userId) throws DatabaseException {
        String sql = "DELETE FROM monitored_flights WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, monitoredFlightId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete monitored flight id=" + monitoredFlightId, e);
        }
    }

    private MonitoredFlight mapRow(ResultSet rs) throws SQLException {
        return new MonitoredFlight(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("flight_id"),
                LocalDateTime.parse(rs.getString("created_at"))
        );
    }
}
