package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.Flight;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data-access object for the {@code flights} table. */
public class FlightDAO {

    public Flight insert(Flight flight) throws DatabaseException {
        String sql = "INSERT INTO flights (airline, flight_number, origin, destination, " +
                "departure_time, arrival_time, duration_minutes, stops, price, currency, source, scraped_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, flight.getAirline());
            ps.setString(2, flight.getFlightNumber());
            ps.setString(3, flight.getOrigin());
            ps.setString(4, flight.getDestination());
            ps.setString(5, flight.getDepartureTime().toString());
            ps.setString(6, flight.getArrivalTime().toString());
            ps.setInt(7, flight.getDurationMinutes());
            ps.setInt(8, flight.getStops());
            ps.setDouble(9, flight.getPrice());
            ps.setString(10, flight.getCurrency());
            ps.setString(11, flight.getSource());
            ps.setString(12, flight.getScrapedAt().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    flight.setId(keys.getInt(1));
                }
            }
            return flight;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert flight: " + flight, e);
        }
    }

    public List<Flight> findByRoute(String origin, String destination) throws DatabaseException {
        String sql = "SELECT * FROM flights WHERE origin = ? AND destination = ? ORDER BY price ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, origin);
            ps.setString(2, destination);
            try (ResultSet rs = ps.executeQuery()) {
                List<Flight> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search flights " + origin + "->" + destination, e);
        }
    }

    public Optional<Flight> findById(int id) throws DatabaseException {
        String sql = "SELECT * FROM flights WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch flight id=" + id, e);
        }
    }

    private Flight mapRow(ResultSet rs) throws SQLException {
        return new Flight(
                rs.getInt("id"),
                rs.getString("airline"),
                rs.getString("flight_number"),
                rs.getString("origin"),
                rs.getString("destination"),
                LocalDateTime.parse(rs.getString("departure_time")),
                LocalDateTime.parse(rs.getString("arrival_time")),
                rs.getInt("duration_minutes"),
                rs.getInt("stops"),
                rs.getDouble("price"),
                rs.getString("currency"),
                rs.getString("source"),
                LocalDateTime.parse(rs.getString("scraped_at"))
        );
    }
}
