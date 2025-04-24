package org.example;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ProductService_1 {

    public List<Map<String, Object>> getTableData(String tableName) throws SQLException {
        // This could later be replaced by real DB queries
        switch (tableName) {
            case "burger":
                return List.of(
                        Map.of("Product_ID", 1, "Product_Name", "Cheeseburger"),
                        Map.of("Product_ID", 2, "Product_Name", "Veggie Burger")
                );
            case "drinks":
                return List.of(
                        Map.of("Product_ID", 3, "Product_Name", "Coke"),
                        Map.of("Product_ID", 4, "Product_Name", "Sprite")
                );
            case "fries":
                return List.of(
                        Map.of("Product_ID", 6,
                                "Product_Name", "Crispy Fries",
                                "fries_swedish_name", "Krispiga pommes",
                                "fries_description", "Golden and crispy potato fries.",
                                "fries_swedish_description", "Gyldene och krispiga pommes frites.",
                                "fries_price", 25.50,
                                "fries_dietRestriction", "VEG",
                                "fries_stock", 150,
                                "fries_size", "MD")
                );
            default:
                return List.of();
        }
    }
}