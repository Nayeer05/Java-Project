package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.PriceAlert;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for the {@code price_alerts} table. */
public class PriceAlertDAO {

    public PriceAlert insert(PriceAlert alert) throws DatabaseException {
        String sql = "INSERT INTO price_alerts (monitored_flight_id, target_price, is_active, created_at) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, alert.getMonitoredFlightId());
            ps.setDouble(2, alert.getTargetPrice());
            ps.setInt(3, alert.isActive() ? 1 : 0);
            ps.setString(4, alert.getCreatedAt().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new PriceAlert(keys.getInt(1), alert.getMonitoredFlightId(),
                            alert.getTargetPrice(), alert.isActive(), alert.getCreatedAt());
                }
            }
            return alert;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert price alert", e);
        }
    }

    public List<PriceAlert> findActiveAlerts() throws DatabaseException {
        String sql = "SELECT * FROM price_alerts WHERE is_active = 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<PriceAlert> alerts = new ArrayList<>();
            while (rs.next()) {
                alerts.add(mapRow(rs));
            }
            return alerts;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch active price alerts", e);
        }
    }

    public int countActiveByUser(int userId) throws DatabaseException {
        String sql = "SELECT COUNT(*) AS cnt FROM price_alerts pa " +
                "JOIN monitored_flights mf ON pa.monitored_flight_id = mf.id " +
                "WHERE mf.user_id = ? AND pa.is_active = 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("cnt") : 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count active alerts for userId=" + userId, e);
        }
    }

    public List<PriceAlert> findByMonitoredFlight(int monitoredFlightId) throws DatabaseException {
        String sql = "SELECT * FROM price_alerts WHERE monitored_flight_id = ? AND is_active = 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, monitoredFlightId);
            try (ResultSet rs = ps.executeQuery()) {
                List<PriceAlert> alerts = new ArrayList<>();
                while (rs.next()) {
                    alerts.add(mapRow(rs));
                }
                return alerts;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch alerts for monitoredFlightId=" + monitoredFlightId, e);
        }
    }

    public void deactivate(int alertId) throws DatabaseException {
        String sql = "UPDATE price_alerts SET is_active = 0 WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alertId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to deactivate alert id=" + alertId, e);
        }
    }

    private PriceAlert mapRow(ResultSet rs) throws SQLException {
        return new PriceAlert(
                rs.getInt("id"),
                rs.getInt("monitored_flight_id"),
                rs.getDouble("target_price"),
                rs.getInt("is_active") == 1,
                LocalDateTime.parse(rs.getString("created_at"))
        );
    }
}
