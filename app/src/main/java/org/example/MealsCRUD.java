package org.example;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

import org.example.*;

public class MealsCRUD {
    public static int addMeal(Meal meal) {
        String query = "INSERT INTO meal (meal_name, meal_name_swedish, meal_description, meal_description_swedish, meal_price,meal_stock, meal_diet_restriction, meal_image, kids_size_meal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = new DatabaseManager().getConnection();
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
        String tableName = productType;
        String idColumn = productType + "_id";

        String query = String.format("SELECT 1 FROM %s WHERE %s = ?", tableName, idColumn);
        System.out.println("Executing: " + query + " with productId: " + productId); // Enhanced debug output

        try (Connection conn = new DatabaseManager().getConnection();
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

    /**
     * Finds which product table contains the given product ID
     */
    private static String findProductType(int productId) {
        String[] productTypes = {"burger", "drink", "fries", "sauce", "nugget", "dessert"};

        System.out.println("Looking for product ID: " + productId + " in all tables");

        for (String productType : productTypes) {
            System.out.println("Checking table: " + productType);
            if (doesProductExist(productType, productId)) {
                System.out.println("Found product ID " + productId + " in table: " + productType);
                return productType;
            }
        }
        System.out.println("Product ID " + productId + " not found in any table");
        return null;
    }

    /**
     * NEW METHOD: Add product to meal with specified product type
     */
    public static boolean addProductToMeal(int mealId, int productId, int stock, String productType) {
        // Verify the product exists in the specified table
        if (!doesProductExist(productType, productId)) {
            System.err.println("Product ID " + productId + " not found in table " + productType);
            return false;
        }

        String tableName = "meal_" + productType;
        String productIdColumn = productType + "_id";
        String countColumn = "meal_" + productType + "_count";

        // Use INSERT ... ON DUPLICATE KEY UPDATE to handle duplicate entries
        String query = String.format(
                "INSERT INTO %s (meal_id, %s, %s) VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE %s = %s + VALUES(%s)",
                tableName, productIdColumn, countColumn, countColumn, countColumn, countColumn
        );

        System.out.println("Adding product ID " + productId + " from table " + productType + " to meal " + mealId);

        try (Connection conn = new DatabaseManager().getConnection();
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

    /**
     * UPDATED METHOD: Auto-detects the product type (kept for backward compatibility)
     * This method should only be used when you don't know the product type
     */
    public static boolean addProductToMeal(int mealId, int productId, int stock) {
        // Find which table this product belongs to
        String productType = findProductType(productId);
        if (productType == null) {
            System.err.println("Product ID " + productId + " not found in any table");
            return false;
        }

        // Call the new method with the detected product type
        return addProductToMeal(mealId, productId, stock, productType);
    }

    /**
     * Legacy method - kept for backward compatibility but now just calls the simplified version
     */
    public static boolean addProductMeal(String tableName, String productType, int mealId, int productId, int stock) {
        // Just use the new simplified method that auto-detects product type
        return addProductToMeal(mealId, productId, stock);
    }
}