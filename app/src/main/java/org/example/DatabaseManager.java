package org.example;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseManager {
    private final String url      = "jdbc:mysql://127.0.0.1:3306/mydb";
    private final String user     = "root";
    private final String password = "";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getConnectionStatus() {
        try (Connection conn = getConnection()) {
            return "Driver found and connected to mydb";
        } catch (SQLException e) {
            return "DB error: " + e.getMessage();
        }
    }

    public Set<String> getTableNames() {
        Set<String> tables = new HashSet<>();
        try (Connection conn = getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            try (ResultSet rs = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }
        } catch (SQLException e) {
            // ignore
        }
        return tables;
    }

    public List<String> getSearchRes(String searchText, String tableName) {
        List<String> results = new ArrayList<>();
        String columnName = "";  // Default column
    
        // set names for query in current table
        if (tableName.equals("burger")) {
            columnName = "burger_name";  //burger
        } else if (tableName.equals("fries")) {
            columnName = "fries_name";
        } else if (tableName.equals("drinks")) {
            columnName = "drink_name";
        }

        /* Logic for searching in swedish
        if (Babel.getLanguage == en)
        normal query....
        else 
            if (tableName.equals("burger in swedish")) {
                columnName = "burger_name_swedish";  //burger
            } else if (tableName.equals("fries in swedish")) {
                columnName = "fries_swedish_name";
            } else if (tableName.equals("drinks in swedish")) {
                columnName = "drink_swedish_name";
            }
        */
    
        String query = "SELECT " + columnName + " FROM " + tableName + " WHERE " + columnName + " LIKE ?";
        
        // get the connection
        try (Connection conn = getConnection(); 
            PreparedStatement stmt = conn.prepareStatement(query)) {
             
            // Search text with wildcard
            stmt.setString(1, "%" + searchText + "%");  
            ResultSet rs = stmt.executeQuery();
            
            // get results
            while (rs.next()) {
                results.add(rs.getString(columnName));
            }
        } catch (SQLException e) {
            e.printStackTrace();  // db errors
        }
        
        return results;
    }
    
}