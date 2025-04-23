// src/main/java/org/example/DatabaseManager.java
package org.example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class DatabaseManager {
    // point directly at your schema:
    private final String url = "jdbc:mysql://127.0.0.1:3306/mydb";
    private final String user = "root";
    private final String password = ""; // or your actual password

    /** 
     * Get a live connection to the DB. 
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** 
     * Attempts to connect and returns a human-readable status.
     */
    public String getConnectionStatus() {
        try (Connection conn = getConnection()) {
            return "Driver found and connected to mydb";
        } catch (SQLException e) {
            return "DB error: " + e.getMessage();
        }
    }

    /**
     * Returns the set of table names in the current schema.
     */
    public Set<String> getTableNames() {
        Set<String> tables = new HashSet<>();
        try (Connection conn = getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            // only real tables, not views
            try (ResultSet rs = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }
        } catch (SQLException e) {
            // if there was an error, just return empty set
        }
        return tables;
    }
}