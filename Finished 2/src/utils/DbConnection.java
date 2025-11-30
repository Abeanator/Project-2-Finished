package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {

    // Option 1: Using forward slashes (recommended)
    private static final String URL =
        "jdbc:sqlite:C:/Users/luisa/OneDrive/Desktop/Eclipse Projects/Database/Hotel1.db";

    // Option 2: Using escaped backslashes (does the same thing)
    // private static final String URL =
    //     "jdbc:sqlite:C:\\Users\\luisa\\OneDrive\\Desktop\\Eclipse Projects\\Database\\Hotel1.db";

    private static Connection conn = null;

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL);
                System.out.println("✅ Connected to database.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
        }
        return conn;
    }
}
