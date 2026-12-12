package com.flightmonitor.dao;

import com.flightmonitor.database.DatabaseManager;
import com.flightmonitor.exception.DatabaseException;
import com.flightmonitor.model.SearchHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Data-access object for the {@code search_history} table. */
public class SearchHistoryDAO {

    public SearchHistory insert(SearchHistory history) throws DatabaseException {
        String sql = "INSERT INTO search_history (user_id, origin, destination, travel_date, searched_at) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, history.getUserId());
            ps.setString(2, history.getOrigin());
            ps.setString(3, history.getDestination());
            ps.setString(4, history.getTravelDate().toString());
            ps.setString(5, history.getSearchedAt().toString());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new SearchHistory(keys.getInt(1), history.getUserId(), history.getOrigin(),
                            history.getDestination(), history.getTravelDate(), history.getSearchedAt());
                }
            }
            return history;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert search history", e);
        }
    }

    /** Most recent searches for a user, newest first, capped at {@code limit} rows. */
    public List<SearchHistory> findRecentByUser(int userId, int limit) throws DatabaseException {
        String sql = "SELECT * FROM search_history WHERE user_id = ? ORDER BY searched_at DESC LIMIT ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<SearchHistory> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(new SearchHistory(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("origin"),
                            rs.getString("destination"),
                            LocalDate.parse(rs.getString("travel_date")),
                            LocalDateTime.parse(rs.getString("searched_at"))
                    ));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch search history for userId=" + userId, e);
        }
    }
}
