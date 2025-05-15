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

  public void updateProductData(String table, String primaryKey, Object keyValue,
                                Map<String, Object> updatedRow) throws SQLException {
    StringBuilder sql = new StringBuilder("UPDATE " + table + " SET ");
    List<Object> values = new ArrayList<>();

    for (Map.Entry<String, Object> entry : updatedRow.entrySet()) {
      if (!entry.getKey().equals(primaryKey)) {
        sql.append(entry.getKey()).append(" = ?, ");
        values.add(entry.getValue());
      }
    }
    sql.setLength(sql.length() - 2); // remove trailing comma
    sql.append(" WHERE ").append(primaryKey).append(" = ?");
    values.add(keyValue);

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {
      for (int i = 0; i < values.size(); i++) {
        ps.setObject(i + 1, values.get(i));
      }
      ps.executeUpdate();
    }
  }

  public void deleteProduct(String table, String primaryKey, Object keyValue) throws SQLException {
    String sql = "DELETE FROM " + table + " WHERE " + primaryKey + " = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setObject(1, keyValue);
      ps.executeUpdate();
    }
  }
}
