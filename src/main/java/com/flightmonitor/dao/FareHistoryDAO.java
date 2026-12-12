package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.FareRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for the {@code fare_history} table. */
public class FareHistoryDAO {

    public FareRecord insert(FareRecord record) throws DatabaseException {
        String sql = "INSERT INTO fare_history (monitored_flight_id, price, recorded_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, record.getMonitoredFlightId());
            ps.setDouble(2, record.getPrice());
            ps.setString(3, record.getRecordedAt().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new FareRecord(keys.getInt(1), record.getMonitoredFlightId(),
                            record.getPrice(), record.getRecordedAt());
                }
            }
            return record;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert fare history record", e);
        }
    }

    public List<FareRecord> findByMonitoredFlight(int monitoredFlightId) throws DatabaseException {
        String sql = "SELECT * FROM fare_history WHERE monitored_flight_id = ? ORDER BY recorded_at ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, monitoredFlightId);
            try (ResultSet rs = ps.executeQuery()) {
                List<FareRecord> records = new ArrayList<>();
                while (rs.next()) {
                    records.add(new FareRecord(
                            rs.getInt("id"),
                            rs.getInt("monitored_flight_id"),
                            rs.getDouble("price"),
                            LocalDateTime.parse(rs.getString("recorded_at"))
                    ));
                }
                return records;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch fare history for monitoredFlightId=" + monitoredFlightId, e);
        }
    }

    /** Returns the most recently recorded price for a monitored flight, or -1 if none exists. */
    public double findLatestPrice(int monitoredFlightId) throws DatabaseException {
        String sql = "SELECT price FROM fare_history WHERE monitored_flight_id = ? " +
                "ORDER BY recorded_at DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, monitoredFlightId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("price") : -1;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch latest price for monitoredFlightId=" + monitoredFlightId, e);
        }
    }
}
