package org.example;
import java.sql.*;

import java.util.*;

public class DatabaseDAO {

        public List<Map<String, Object>> getTableData(String tableName) throws SQLException {
            List<Map<String, Object>> rows = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 Statement stmnt = conn.createStatement();
                 ResultSet rs = stmnt.executeQuery("SELECT * FROM " + tableName)) {

                ResultSetMetaData meta = rs.getMetaData();

                int colCount = meta.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();

                    for (int i = 1; i <= colCount; i++) {
                        row.put(meta.getColumnName(i), rs.getObject(i));
                    }
                    rows.add(row);
                }
            }
            return rows;
        }

        public void editProduct(String table, String primaryKey, Object keyValue, Map<String, Object> updatedRow) {
                StringBuilder sql = new StringBuilder("UPDATE " + table + " SET ");
                List<Map<String, Object>> values = new ArrayList<>();

                for(Map.Entry<String, Object> entry: updatedRow.entrySet()) {
                    if(entry.getKey() != primaryKey) {

                    }
                }
        }


}

