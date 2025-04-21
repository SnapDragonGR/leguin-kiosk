package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    // write your own jdbc if needed.
    private final String url = "jdbc:mysql://127.0.0.1:3306/?user=root";

    /** 
     * Attempts to connect and returns a human‑readable status.
     */
    public String getConnectionStatus() {
        try (Connection conn = DriverManager.getConnection(url)) {
            return "Driver found and connected";
        } catch (SQLException e) {
            return "DB error: " + e.getMessage();
        }
    }
}