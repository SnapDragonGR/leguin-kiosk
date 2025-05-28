package org.example.category;

import org.example.DBConnection_1;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class mealsCRUD {

    public static int addMeal(Meal meal){
        String query = "INSERT INTO meal (meal_name, meal_name_swedish, meal_description, meal_description_swedish, meal_price,meal_stock, meal_diet_restriction, meal_image, kids_size_meal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query,Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1,meal.getName());
            stmt.setString(2,meal.getNameSwedish());
            stmt.setString(3,meal.getDescription());
            stmt.setString(4,meal.getDescriptionSwedish());
            stmt.setBigDecimal(5,meal.getPrice());
            stmt.setInt(6,meal.getStock());
            stmt.setString(7,meal.getDietRestriction());
            stmt.setBytes(8, meal.getImage());
            stmt.setBoolean(9,meal.isKidsSize());

            stmt.executeUpdate();
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            } else {
                throw new SQLException("Creating meal failed, no ID obtained.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -0;
        }
    }

    private static boolean doesProductExist(String productType, int productId) {
        // Handle potential pluralization or different naming conventions
        String tableName = productType; // or productType + "s" if your tables are plural
        String idColumn = productType + "_id"; // or adjust if different

        String query = String.format("SELECT 1 FROM %s WHERE %s = ?", tableName, idColumn);
        System.out.println("Executing: " + query); // Debug output

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean addProductMeal(String tableName, String productType, int mealId, int productId, int stock) {
        // Check if the product exists first
        if(!doesProductExist(productType, productId)) {
            System.err.println("Product ID " + productId + " not found in table " + productType);
            return false;
        }

        String productIdColumn = productType + "_id";
        String countColumn = "meal_" + productType + "_count";

        // Use INSERT ... ON DUPLICATE KEY UPDATE to handle duplicate entries
        String query = String.format(
                "INSERT INTO %s (meal_id, %s, %s) VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE %s = %s + VALUES(%s)",
                tableName, productIdColumn, countColumn, countColumn, countColumn, countColumn
        );

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, mealId);
            stmt.setInt(2, productId);
            stmt.setInt(3, stock);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Alternative method if you want to check for existing entries first
    public static boolean addProductMealWithCheck(String tableName, String productType, int mealId, int productId, int stock) {
        // Check if the product exists first
        if(!doesProductExist(productType, productId)) {
            System.err.println("Product ID " + productId + " not found in table " + productType);
            return false;
        }

        String productIdColumn = productType + "_id";
        String countColumn = "meal_" + productType + "_count";

        try (Connection conn = DBConnection_1.getConnection()) {
            // First check if the combination already exists
            String checkQuery = String.format("SELECT %s FROM %s WHERE meal_id = ? AND %s = ?",
                    countColumn, tableName, productIdColumn);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, mealId);
                checkStmt.setInt(2, productId);

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        // Record exists, update the count
                        int currentCount = rs.getInt(1);
                        String updateQuery = String.format("UPDATE %s SET %s = ? WHERE meal_id = ? AND %s = ?",
                                tableName, countColumn, productIdColumn);

                        try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                            updateStmt.setInt(1, currentCount + stock);
                            updateStmt.setInt(2, mealId);
                            updateStmt.setInt(3, productId);

                            return updateStmt.executeUpdate() > 0;
                        }
                    } else {
                        // Record doesn't exist, insert new one
                        String insertQuery = String.format("INSERT INTO %s (meal_id, %s, %s) VALUES (?, ?, ?)",
                                tableName, productIdColumn, countColumn);

                        try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                            insertStmt.setInt(1, mealId);
                            insertStmt.setInt(2, productId);
                            insertStmt.setInt(3, stock);

                            return insertStmt.executeUpdate() > 0;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Map<String, Object>> getMealProductsWithDetails(int mealId, String productType) throws SQLException {
        String sql = "SELECT mp.*, p.* FROM meal_" + productType + " mp " +
                "JOIN " + productType + " p ON mp." + productType + "_id = p." + productType + "_id " +
                "WHERE mp.meal_id = ?";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mealId);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    for (int i = 1; i <= colCount; i++) {
                        row.put(meta.getColumnName(i), rs.getObject(i));
                    }
                    results.add(row);
                }
            }
        }

        return results;
    }
}