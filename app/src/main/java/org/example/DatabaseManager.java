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
    private final String password = "Nekem32cm";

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
        String columnName = "drink_name";  // Default column name
    
        //if (whatever.language != sv) {

        if (tableName.equals("burger")) {
            columnName = "burger_name";  // burger
        } else if (tableName.equals("fries")) {
            columnName = "fries_name"; //fries
        }
    
        
        /* } else {
            columName = "drink_in_swedish";
        //  if (tableName.equals("burgerInSwedish")) {
                columName = "burger_name_in_swedish??";
         }  else  if (tableName.equals("Fries in swedish") {
                columName = "fries in swedish";    
         }
        } */


        String query = "SELECT " + columnName + " FROM " + tableName + " WHERE " + columnName + " LIKE ?";
        
        // Use the getConnection() method to get the connection
        try (Connection conn = getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(query)) {
             
            stmt.setString(1, "%" + searchText + "%");
            
            while (rs.next()) {
                results.add(rs.getString(columnName));
            }
        } catch (SQLException e) {
            e.printStackTrace();  // db error
        }
        
        return results;
    }
    
}