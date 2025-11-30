package dao;

import models.SecurityEvent;
import models.User;
import utils.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SecurityEventDao {

    // ===== INSERT SECURITY EVENTS =====

    private void insertEvent(Integer userId, String eventType, String details) {
        String sql = "INSERT INTO Security_Events (user_id, event_type, event_time, details) VALUES (?, ?, datetime('now'), ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (userId == null)
                ps.setNull(1, Types.INTEGER);
            else
                ps.setInt(1, userId);

            ps.setString(2, eventType);
            ps.setString(3, details);

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("SecurityEventDao.insertEvent ERROR: " + e.getMessage());
        }
    }

    // === PUBLIC EVENT LOGGING METHODS === //

    // 1. Unknown user attempted login
    public void logLoginFailUnknownUser(String username) {
        insertEvent(null, "LOGIN_FAIL_UNKNOWN_USER", "Unknown username: " + username);
    }

    // 2. Wrong password for valid user
    public void logLoginFailWrongPassword(User user) {
        insertEvent(user.getUserId(), "LOGIN_FAIL_WRONG_PASSWORD",
                "Wrong password for user: " + user.getUsername());
    }

    // 3. Successful login
    public void logLoginSuccess(User user) {
        insertEvent(user.getUserId(), "LOGIN_SUCCESS",
                "Successful login for user: " + user.getUsername());
    }

    // ===== GET ALL EVENTS (FOR ADMIN PANEL) =====

    public List<SecurityEvent> getAllEvents() {

        List<SecurityEvent> events = new ArrayList<>();

        String sql = """
            SELECT se.event_id,
                   se.user_id,
                   u.username AS username,
                   se.event_type,
                   se.event_time,
                   se.details
            FROM Security_Events se
            LEFT JOIN Users u ON se.user_id = u.user_id
            ORDER BY se.event_id DESC
        """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                events.add(new SecurityEvent(
                        rs.getInt("event_id"),
                        (Integer) rs.getObject("user_id"),
                        rs.getString("username"),
                        rs.getString("event_type"),
                        rs.getString("event_time"),
                        rs.getString("details")
                ));
            }

        } catch (SQLException e) {
            System.out.println("SecurityEventDao.getAllEvents ERROR: " + e.getMessage());
        }

        return events;
    }
}
