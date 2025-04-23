// src/main/java/org/example/CategoryScreen.java
package org.example;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class CategoryScreen {
    private final FlowPane categoryPane;

    public CategoryScreen() {
        categoryPane = new FlowPane();
        categoryPane.setPadding(new Insets(20));
        categoryPane.setHgap(30);
        categoryPane.setVgap(30);
        categoryPane.setAlignment(Pos.CENTER);

        // mapping from display name → actual table name
        Map<String, String> displayToTable = new LinkedHashMap<>();
        displayToTable.put("Burgers",     "burger");
        displayToTable.put("Drinks",      "drinks");
        displayToTable.put("Fries",       "fries");
        displayToTable.put("Happy Meal",  "meal");          // your 'meal' table holds Happy Meal entries

        // matching image paths
        Map<String, String> displayToImage = new LinkedHashMap<>();
        displayToImage.put("Burgers",    "/images/burgers.png");
        displayToImage.put("Drinks",     "/images/drinks.png");
        displayToImage.put("Fries",      "/images/fries.png");
        displayToImage.put("Happy Meal", "/images/happy_meal.png");

        // fetch existing tables from the DB
        DatabaseManager db = new DatabaseManager();
        Set<String> tables = db.getTableNames();

        // only show categories for which a corresponding table exists
        for (String displayName : displayToTable.keySet()) {
            String tableName = displayToTable.get(displayName);
            if (tables.contains(tableName)) {
                categoryPane.getChildren().add(
                    createCategoryBox(displayName, displayToImage.get(displayName))
                );
            }
        }
    }

    private VBox createCategoryBox(String name, String resourcePath) {
        Image img = loadImage(resourcePath);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(200);
        iv.setFitHeight(200);

        Label label = new Label(name);
        label.setStyle("-fx-font-size: 18px;");

        VBox box = new VBox(10, iv, label);
        box.setAlignment(Pos.CENTER);
        box.setStyle(
            "-fx-cursor: hand;"
          + "-fx-background-color: #f0f0f0;"
          + "-fx-background-radius: 8;"
          + "-fx-padding: 10;"
        );
        box.setOnMouseClicked(e -> handleCategoryClick(name));
        return box;
    }

    private Image loadImage(String path) {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            System.err.println("Could not find image: " + path);
            // transparent fallback pixel
            return new Image("data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGMA"
                + "AQAABQABDQottAAAAABJRU5ErkJggg==");
        }
        return new Image(is);
    }

    private void handleCategoryClick(String category) {
        System.out.println("Category selected: " + category);
        // you can later use 'category' to load items from the corresponding table
    }

    /** Exposes the category grid as a JavaFX node */
    public Parent getView() {
        return categoryPane;
    }
}