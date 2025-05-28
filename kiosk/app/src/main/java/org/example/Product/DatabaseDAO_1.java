package org.example.Product;

import java.io.*;
import java.sql.*;
import java.util.*;
import org.example.DBConnection_1;

public class DatabaseDAO_1{

    // ==================== BASIC CRUD OPERATIONS ====================

    /**
     * Get all data from a table
     */
    public List<Map<String, Object>> getTableData(String tableName) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = "SELECT * FROM " + tableName;

        try (Connection conn = DBConnection_1.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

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

    /**
     * Get a single record by ID
     */
    public Map<String, Object> getRecordById(String tableName, String primaryKey, Object keyValue) throws SQLException {
        String sql = "SELECT * FROM " + tableName + " WHERE " + primaryKey + " = ?";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, keyValue);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    Map<String, Object> row = new HashMap<>();

                    for (int i = 1; i <= colCount; i++) {
                        row.put(meta.getColumnName(i), rs.getObject(i));
                    }
                    return row;
                }
            }
        }
        return null;
    }

    /**
     * Create a new product record
     */
    public int createProduct(String tableName, Map<String, Object> productData) throws SQLException {
        StringBuilder sql = new StringBuilder("INSERT INTO " + tableName + " (");
        StringBuilder values = new StringBuilder("VALUES (");
        List<Object> params = new ArrayList<>();

        for (String column : productData.keySet()) {
            sql.append(column).append(", ");
            values.append("?, ");
            params.add(productData.get(column));
        }

        // Remove trailing commas
        sql.setLength(sql.length() - 2);
        values.setLength(values.length() - 2);

        sql.append(") ").append(values).append(")");

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString(), Statement.RETURN_GENERATED_KEYS)) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating record failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Update product data - WORKING VERSION
     */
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

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < values.size(); i++) {
                ps.setObject(i + 1, values.get(i));
            }

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Update failed, no rows affected. Record may not exist.");
            }
        }
    }

    /**
     * Delete product - WORKING VERSION
     */
    public void deleteProduct(String table, String primaryKey, Object keyValue) throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE " + primaryKey + " = ?";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, keyValue);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new SQLException("Delete failed, no rows affected. Record may not exist.");
            }
        }
    }

    // ==================== MEAL CRUD OPERATIONS ====================

    /**
     * Create a new meal - CORRECTED VERSION
     */
    public int createMeal(String mealName, String mealNameSwedish, String mealDescription,
                          String mealDescriptionSwedish, double mealPrice, int mealStock,
                          String mealDietRestriction, byte[] mealImage, boolean kidsSizeMeal) throws SQLException {
        String sql = "INSERT INTO meal (meal_name, meal_name_swedish, meal_description, " +
            "meal_description_swedish, meal_price, meal_stock, meal_diet_restriction, " +
            "meal_image, kids_size_meal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, mealName);
            ps.setString(2, mealNameSwedish);
            ps.setString(3, mealDescription);
            ps.setString(4, mealDescriptionSwedish);
            ps.setDouble(5, mealPrice);
            ps.setInt(6, mealStock);
            ps.setString(7, mealDietRestriction);
            if (mealImage != null) {
                ps.setBytes(8, mealImage);
            } else {
                ps.setNull(8, Types.BLOB);
            }
            ps.setInt(9, kidsSizeMeal ? 1 : 0);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Creating meal failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating meal failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Update meal - CORRECTED VERSION
     */
    public void updateMeal(int mealId, String mealName, String mealNameSwedish, String mealDescription,
                           String mealDescriptionSwedish, double mealPrice, int mealStock,
                           String mealDietRestriction, byte[] mealImage, boolean kidsSizeMeal) throws SQLException {

        String sql;
        if (mealImage != null) {
            sql = "UPDATE meal SET meal_name = ?, meal_name_swedish = ?, meal_description = ?, " +
                "meal_description_swedish = ?, meal_price = ?, meal_stock = ?, " +
                "meal_diet_restriction = ?, meal_image = ?, kids_size_meal = ? WHERE meal_id = ?";
        } else {
            sql = "UPDATE meal SET meal_name = ?, meal_name_swedish = ?, meal_description = ?, " +
                "meal_description_swedish = ?, meal_price = ?, meal_stock = ?, " +
                "meal_diet_restriction = ?, kids_size_meal = ? WHERE meal_id = ?";
        }

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mealName);
            ps.setString(2, mealNameSwedish);
            ps.setString(3, mealDescription);
            ps.setString(4, mealDescriptionSwedish);
            ps.setDouble(5, mealPrice);
            ps.setInt(6, mealStock);
            ps.setString(7, mealDietRestriction);

            if (mealImage != null) {
                ps.setBytes(8, mealImage);
                ps.setInt(9, kidsSizeMeal ? 1 : 0);
                ps.setInt(10, mealId);
            } else {
                ps.setInt(8, kidsSizeMeal ? 1 : 0);
                ps.setInt(9, mealId);
            }

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Update failed, no rows affected. Meal may not exist.");
            }
        }
    }

    /**
     * Delete meal completely - CORRECTED VERSION
     */
    public void deleteMealCompletely(int mealId) throws SQLException {
        try (Connection conn = DBConnection_1.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // First check if meal exists
                if (!mealExists(mealId, conn)) {
                    throw new SQLException("Meal with ID " + mealId + " does not exist.");
                }

                // Delete all product associations first (handle missing tables gracefully)
                String[] productTypes = {"burger", "drink", "fries", "sauce", "nugget", "dessert"};
                for (String productType : productTypes) {
                    try {
                        String deleteSql = "DELETE FROM meal_" + productType + " WHERE meal_id = ?";
                        try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                            ps.setInt(1, mealId);
                            ps.executeUpdate();
                        }
                    } catch (SQLException e) {
                        // Table might not exist, continue with next table
                        System.out.println("Warning: Could not delete from meal_" + productType + ": " + e.getMessage());
                    }
                }

                // Delete the meal itself
                String deleteMealSql = "DELETE FROM meal WHERE meal_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(deleteMealSql)) {
                    ps.setInt(1, mealId);
                    int rowsAffected = ps.executeUpdate();
                    if (rowsAffected == 0) {
                        throw new SQLException("Failed to delete meal. No rows affected.");
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Check if meal exists
     */
    private boolean mealExists(int mealId, Connection conn) throws SQLException {
        String sql = "SELECT 1 FROM meal WHERE meal_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mealId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ==================== IMAGE HANDLING METHODS ====================

    /**
     * Save image to database as BLOB
     */
    public void saveImageToDatabase(String tableName, int itemId, File imageFile) throws SQLException, IOException {
        String imageColumn = tableName + "_image";
        String idColumn = tableName + "_id";
        String updateSQL = "UPDATE " + tableName + " SET " + imageColumn + " = ? WHERE " + idColumn + " = ?";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSQL);
             FileInputStream fis = new FileInputStream(imageFile)) {

            ps.setBlob(1, fis, imageFile.length());
            ps.setInt(2, itemId);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to save image. Record may not exist.");
            }

            System.out.println("Image saved to database for " + tableName + " ID: " + itemId);
        }
    }

    /**
     * Load image from database and save to local directory
     */
    public String loadImageFromDatabase(String tableName, int itemId, String itemName) throws SQLException, IOException {
        String imageColumn = tableName + "_image";
        String idColumn = tableName + "_id";
        String selectSQL = "SELECT " + imageColumn + " FROM " + tableName + " WHERE " + idColumn + " = ?";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSQL)) {

            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Blob blob = rs.getBlob(imageColumn);
                if (blob != null && blob.length() > 0) {
                    // Create images directory if it doesn't exist
                    File imagesDir = new File("src/main/resources/images");
                    if (!imagesDir.exists()) {
                        imagesDir.mkdirs();
                    }

                    String filename = "src/main/resources/images/" +
                        tableName + "_" + itemId + "_" +
                        itemName.toLowerCase().replace(" ", "-").replace("/", "-") + ".png";

                    try (FileOutputStream fos = new FileOutputStream(filename)) {
                        byte[] imageBytes = blob.getBytes(1, (int) blob.length());
                        fos.write(imageBytes);
                        System.out.println("Image loaded for " + itemName + " saved as: " + filename);
                        return filename;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Check if item has an image
     */
    public boolean hasImage(String tableName, int itemId) throws SQLException {
        String imageColumn = tableName + "_image";
        String idColumn = tableName + "_id";
        String selectSQL = "SELECT " + imageColumn + " FROM " + tableName + " WHERE " + idColumn + " = ?";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSQL)) {

            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Blob blob = rs.getBlob(imageColumn);
                return blob != null && blob.length() > 0;
            }
        }
        return false;
    }

    /**
     * Delete image from database
     */
    public void deleteImageFromDatabase(String tableName, int itemId) throws SQLException {
        String imageColumn = tableName + "_image";
        String idColumn = tableName + "_id";
        String updateSQL = "UPDATE " + tableName + " SET " + imageColumn + " = NULL WHERE " + idColumn + " = ?";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSQL)) {

            ps.setInt(1, itemId);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Image deleted from database for " + tableName + " ID: " + itemId);
            }
        }
    }

    // ==================== SEARCH METHODS ====================

    /**
     * Search records by column value
     */
    public List<Map<String, Object>> searchRecords(String tableName, String columnName, String searchValue) throws SQLException {
        String sql = "SELECT * FROM " + tableName + " WHERE " + columnName + " LIKE ?";
        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + searchValue + "%");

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

    // ==================== UTILITY METHODS ====================

    /**
     * Check if table exists
     */
    public boolean tableExists(String tableName) throws SQLException {
        try (Connection conn = DBConnection_1.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
                return rs.next();
            }
        }
    }

    /**
     * Get table column names
     */
    public List<String> getTableColumns(String tableName) throws SQLException {
        List<String> columns = new ArrayList<>();
        String sql = "SELECT * FROM " + tableName + " LIMIT 0";

        try (Connection conn = DBConnection_1.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            for (int i = 1; i <= colCount; i++) {
                columns.add(meta.getColumnName(i));
            }
        }
        return columns;
    }

    // ==================== REMOVED/UNUSED METHODS ====================
    /*
     * The following methods were either unused or redundant:
     * - addProductToMeal() - Complex meal-product associations not needed for basic CRUD
     * - removeProductFromMeal() - Same as above
     * - getMealProducts() - Same as above
     * - getCompleteMealInfo() - Over-complicated for basic meal management
     * - updateMealProducts() - Bulk operations not needed for basic CRUD
     *
     * These can be re-added later if complex meal composition features are needed.
     */
}