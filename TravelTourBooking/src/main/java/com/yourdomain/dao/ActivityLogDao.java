package com.yourdomain.dao;

import com.yourdomain.model.ActivityLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogDao {
    // Stored in UTC, shown in the computer's local time.
    private static final String SELECT = "SELECT log_id, user_id, action, description, "
            + "datetime(timestamp, 'localtime') AS local_time FROM activity_logs ";
    private static final String NEWEST_FIRST = "ORDER BY activity_logs.timestamp DESC, log_id DESC";

    public void logAction(int userId, String actionType, String description) throws SQLException {
        String sql = "INSERT INTO activity_logs (user_id, action, description) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, actionType);
            ps.setString(3, description);
            ps.executeUpdate();
        }
    }

    public List<ActivityLog> getAllLogs() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT + NEWEST_FIRST)) {
            return readLogs(ps);
        }
    }

    public List<ActivityLog> getLogsByUserId(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT + "WHERE user_id = ? " + NEWEST_FIRST)) {
            ps.setInt(1, userId);
            return readLogs(ps);
        }
    }

    /** Deletes all logs and returns how many were removed. */
    public int clearLogs() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM activity_logs")) {
            return ps.executeUpdate();
        }
    }

    private List<ActivityLog> readLogs(PreparedStatement ps) throws SQLException {
        List<ActivityLog> logs = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                logs.add(new ActivityLog(rs.getInt("log_id"), rs.getInt("user_id"), rs.getString("action"),
                        rs.getString("description"), rs.getString("local_time")));
            }
        }
        return logs;
    }
}
