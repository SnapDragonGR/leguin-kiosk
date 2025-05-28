package org.example;

import org.example.category.Meal;
import org.example.category.mealsCRUD;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class mealsCRUDTest {

    @Test
    public void testAddMeal() {
        // Arrange
        Meal meal = new Meal(
                0,
                "Test Burger",
                "Test Hamburgare",
                "Test Description",
                "Test Beskrivning",
                new BigDecimal("99.99"),
                10,
                "Vegetarian",
                new byte[]{1, 2, 3}, // dummy image byte array
                false
        );

        // Act
        int mealId = mealsCRUD.addMeal(meal);

        // Assert
        assertTrue(mealId > 0, "Meal ID should be greater than 0");
        System.out.println("Created meal ID: " + mealId);
    }

    @Test
    public void testAddProductMealBurger() {
        // Arrange
        int dummyMealId = 1;
        int dummyBurgerId = 1;
        int stock = 2;
        String tableName = "meal_burger";
        String productType = "burger";

        // Act
        boolean result = mealsCRUD.addProductMeal(tableName, productType, dummyMealId, dummyBurgerId, stock);

        // Assert
        assertTrue(result, "addProductMealByType should return true for burger");
        System.out.println("Successfully added burger to meal");
    }

    @Test
    public void testAddProductMealNugget() {
        // Arrange
        int dummyMealId = 1;
        int dummyNuggetId = 1;
        int stock = 10;
        String tableName = "meal_nugget";
        String productType = "nugget";

        // Act
        boolean result = mealsCRUD.addProductMeal(tableName, productType, dummyMealId, dummyNuggetId, stock);

        // Assert
        assertTrue(result, "addProductMealByType should return true for nugget");
        System.out.println("Successfully added nugget to meal");
    }

    @Test
    public void testAddProductMealFries() {
        // Arrange
        int dummyMealId = 1;
        int dummyFriesId = 1;
        int stock = 1;
        String tableName = "meal_fries";
        String productType = "fries";

        // Act
        boolean result = mealsCRUD.addProductMeal(tableName, productType, dummyMealId, dummyFriesId, stock);

        // Assert
        assertTrue(result, "addProductMealByType should return true for fries");
        System.out.println("Successfully added fries to meal");
    }

    @Test
    public void testAddProductMealDessert() {
        // Arrange
        int dummyMealId = 1;
        int dummyDessertId = 1;
        int stock = 1;
        String tableName = "meal_dessert";
        String productType = "dessert";

        // Act
        boolean result = mealsCRUD.addProductMeal(tableName, productType, dummyMealId, dummyDessertId, stock);

        // Assert
        assertTrue(result, "addProductMealByType should return true for dessert");
        System.out.println("Successfully added dessert to meal");
    }

    @Test
    public void testAddMultipleProductsToMeal() {
        // Arrange
        int mealId = 1; // Ensure this meal exists in your test DB

        // Act & Assert - Add multiple products to the same meal
        boolean burgerResult = mealsCRUD.addProductMeal("meal_burger", "burger", mealId, 1, 2);
        assertTrue(burgerResult, "Should successfully add burger to meal");

        boolean nuggetResult = mealsCRUD.addProductMeal("meal_nugget", "nugget", mealId, 1, 6);
        assertTrue(nuggetResult, "Should successfully add nuggets to meal");

        boolean friesResult = mealsCRUD.addProductMeal("meal_fries", "fries", mealId, 1, 1);
        assertTrue(friesResult, "Should successfully add fries to meal");

        System.out.println("Successfully created complete meal with burger, nuggets, and fries");
    }

    @Test
    public void testAddProductMealWithInvalidProductType() {
        // Arrange
        int dummyMealId = 1;
        int dummyProductId = 1;
        int stock = 1;
        String tableName = "meal_invalid";
        String invalidProductType = "pizza"; // This doesn't exist in your schema

        // Act & Assert
        // This should either return false or throw an exception depending on your implementation
        assertThrows(SQLException.class, () -> {
            mealsCRUD.addProductMeal(tableName, invalidProductType, dummyMealId, dummyProductId, stock);
        }, "Should throw SQLException for invalid product type");
    }

    @Test
    public void testAddProductMealWithZeroStock() {
        // Arrange
        int dummyMealId = 1;
        int dummyBurgerId = 1;
        int zeroStock = 0;
        String tableName = "meal_burger";
        String productType = "burger";

        // Act
        boolean result = mealsCRUD.addProductMeal(tableName, productType, dummyMealId, dummyBurgerId, zeroStock);

        // Assert
        assertTrue(result, "Should allow zero stock (might be valid business case)");
        System.out.println("Successfully added product with zero stock");
    }
}