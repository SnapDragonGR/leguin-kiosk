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

  public void editProduct(String table, String primaryKey, Object keyValue, Map<String, Object> updatedRow) throws SQLException {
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

  // ✅ NEW METHOD: Insert a product into the database
  public void addProduct(Map<String, Object> productData) throws SQLException {
    String sql = "INSERT INTO products (name, swedish_name, price, stock, kids_sized, diet_restrictions, description, swedish_description) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

      ps.setString(1, (String) productData.get("name"));
      ps.setString(2, (String) productData.get("swedish_name"));
      ps.setDouble(3, (double) productData.get("price"));
      ps.setInt(4, (int) productData.get("stock"));
      ps.setBoolean(5, (boolean) productData.get("kids_sized"));
      ps.setString(6, (String) productData.get("diet_restrictions"));
      ps.setString(7, (String) productData.get("description"));
      ps.setString(8, (String) productData.get("swedish_description"));

      ps.executeUpdate();
    }
  }
}


