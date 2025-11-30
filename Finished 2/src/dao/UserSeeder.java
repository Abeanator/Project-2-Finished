package dao;

import utils.DbConnection;
import utils.HashUtil;
import java.sql.*;

public class UserSeeder {

    public static void seedUsers() {
        // Use the same name SQLite shows in the error: Users
        // (SQLite is case-insensitive for table names, so "users" also works)
        String checkSql = "SELECT COUNT(*) FROM Users WHERE username = ?";
        String insertSql = "INSERT INTO Users (username, password_hash, role) VALUES (?, ?, ?)";

        // username, plainTextPassword, role
        Object[][] users = {
            {"Abraham", "admin123", "ADMIN"},
            {"Idris", "password123", "STAFF"},
            {"William", "password123", "STAFF"}
        };

        try (Connection conn = DbConnection.getConnection()) {
            for (Object[] user : users) {
                String username = (String) user[0];
                String plainPassword = (String) user[1];
                String role = (String) user[2];

                // Check if user exists
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setString(1, username);
                    ResultSet rs = checkStmt.executeQuery();

                    if (rs.next() && rs.getInt(1) == 0) {
                        // Insert new user with hashed password
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setString(1, username);
                            insertStmt.setString(2, HashUtil.hashPassword(plainPassword));
                            insertStmt.setString(3, role);
                            insertStmt.executeUpdate();
                            System.out.println("✅ User seeded: " + username + " (" + role + ")");
                        }
                    } else {
                        System.out.println("ℹ️ User already exists: " + username);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error seeding users: " + e.getMessage());
        }
    }
}
