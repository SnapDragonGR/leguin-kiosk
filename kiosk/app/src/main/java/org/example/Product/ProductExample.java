package org.example.Product;

public class ProductExample {

    public static void main(String[] args) {
        DatabaseDAO_1 productDAO = new DatabaseDAO_1();

        // First, add bread if needed
        System.out.println("Example 0: Adding bread (required for burger)");
        Product_1 bread = new Product_1();
        bread.setProductName("Sesame Bun");
        bread.setProductSwedishName("Sesambulle");
        bread.setProductDescription("Soft sesame seed bun");
        bread.setProductSwedishDescription("Mjuk sesamfröbulle");
        bread.setProductPrice(1.50);
        bread.setProductStock(100);
        bread.setKidsSize(false);

        int breadId = productDAO.addProduct("bread", bread);
        System.out.println("Added bread with ID: " + breadId);

        // Now add the burger using that bread
        System.out.println("\nExample 1: Adding a burger");
        Product_1 burger = new Product_1();
        burger.setProductName("Classic Cheeseburger");
        burger.setProductSwedishName("Klassisk Ostburgare");
        burger.setProductDescription("Delicious beef patty with melted cheese");
        burger.setProductSwedishDescription("Läcker nötfärsbiff med smält ost");
        burger.setProductPrice(8.99);
        burger.setProductStock(50);
        burger.setProductDietRestriction(null);
        burger.setKidsSize(false);
        burger.setBreadId(breadId); // Use the bread we just created

        int burgerId = productDAO.addProduct("burger", burger);
        System.out.println("Added burger with ID: " + burgerId);

        // Rest of your examples...
    }
}

