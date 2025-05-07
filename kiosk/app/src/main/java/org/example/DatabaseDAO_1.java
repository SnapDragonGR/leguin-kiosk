package org.example;
import org.checkerframework.checker.units.qual.N;

import java.sql.*;
import java.util.*;

public class DatabaseDAO_1 {

    public List<Map<String, Object>> getTableData(String tableName) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection_1.getConnection();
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
            if (entry.getKey() != primaryKey) {
                sql.append(entry.getKey()).append(" = ?, ");
                values.add(entry.getValue());
            }
        }
        sql.setLength(sql.length() - 2);
        sql.append("WHERE").append(primaryKey).append(" = ?");
        values.add(keyValue);
        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < values.size(); i++) {
                ps.setObject(i + 1, values.get(i));
            }
            ps.executeUpdate();
        }
    }

    public void addProduct(String tableName, Product_1 product) {

        String sql = "INSERT INTO " + tableName + " (productId, productName, productSwedishName, productPrice, productDietRestriction, productStock, productDescription, productSize, productSwedishDescription) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";


        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement stmnt = conn.prepareStatement(sql)) {

            stmnt.setString(1, product.getProductName());
            stmnt.setString(2, product.getProductSwedishName());
            stmnt.setDouble(3, product.getProductPrice());
            stmnt.setString(4, product.getProductDietRestriction());
            stmnt.setInt(5, product.getProductStock());
            stmnt.setString(6, product.getProductDescription());
            stmnt.setString(7, product.getProductSize());
            stmnt.setString(8, product.getProductSwedishDescription());

            int rowsAffected = stmnt.executeUpdate();
            System.out.println("Inserted " + rowsAffected + " row(s) into table: " + tableName);

        } catch (SQLException e) {
            System.out.println("Error inserting product: " + e.getMessage());
        }
    }
}



