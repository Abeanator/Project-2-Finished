package dao;

import models.User;
import utils.DbConnection;
import java.sql.*;

public class UserDao {

    public User findByUsername(String username) {
        String sql = "SELECT user_id, username, password_hash, role FROM Users WHERE username = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                String uname = rs.getString("username");
                String passwordHash = rs.getString("password_hash");
                String role = rs.getString("role");

                return new User(userId, uname, passwordHash, role);
            }

        } catch (SQLException e) {
            System.out.println("❌ Error finding user: " + e.getMessage());
        }

        return null;
    }
}
