package org.example.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ProductService_1 {

    public List<Map<String, Object>> getTableData(String tableName) throws SQLException {
        // This could later be replaced by real DB queries
        switch (tableName) {
            case "burger":
                return List.of(
                        Map.of(
                                "productId", 1,
                                "productName", "Cheeseburger",
                                "productSwedishName", "Ostburgare",
                                "productPrice", 45.50,
                                "productDietRestriction", "MEAT",
                                "productStock", 50,
                                "productDescription", "Classic burger with cheese",
                                "productSize", "MD",
                                "productSwedishDescription", "Klassisk burgare med ost"
                        ),
                        Map.of(
                                "productId", 2,
                                "productName", "Veggie Burger",
                                "productSwedishName", "Vegetarisk Burgare",
                                "productPrice", 40.00,
                                "productDietRestriction", "VEG",
                                "productStock", 30,
                                "productDescription", "Plant-based burger patty",
                                "productSize", "MD",
                                "productSwedishDescription", "Växtbaserad burgare"
                        )
                );
            case "drinks":
                return List.of(
                        Map.of(
                                "productId", 3,
                                "productName", "Coke",
                                "productSwedishName", "Cola",
                                "productPrice", 15.00,
                                "productDietRestriction", "VEG",
                                "productStock", 100,
                                "productDescription", "Refreshing cola drink",
                                "productSize", "MD",
                                "productSwedishDescription", "Uppfriskande coladryck"
                        ),
                        Map.of(
                                "productId", 4,
                                "productName", "Sprite",
                                "productSwedishName", "Sprite",
                                "productPrice", 15.00,
                                "productDietRestriction", "VEG",
                                "productStock", 80,
                                "productDescription", "Lemon-lime soda",
                                "productSize", "MD",
                                "productSwedishDescription", "Citron-lime läsk"
                        )
                );
            case "fries":
                return List.of(
                        Map.of(
                                "productId", 6,
                                "productName", "Crispy Fries",
                                "productSwedishName", "Krispiga pommes",
                                "productPrice", 25.50,
                                "productDietRestriction", "VEG",
                                "productStock", 150,
                                "productDescription", "Golden and crispy potato fries.",
                                "productSize", "MD",
                                "productSwedishDescription", "Gyldene och krispiga pommes frites."
                        )
                );
            default:
                return List.of();
        }
    }
}