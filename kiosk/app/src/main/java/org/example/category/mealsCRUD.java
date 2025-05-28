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

    public static boolean addProductMeal(String tableName, String productType, int mealId, int productId, int stock) {
        String productIdColumn = productType + "_id";
        String countColumn = "meal_" + productType + "_count";

        String query = String.format("INSERT INTO %s (meal_id, %s, %s) VALUES (?, ?, ?)",
                tableName, productIdColumn, countColumn);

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



}