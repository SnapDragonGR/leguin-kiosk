package org.example;

import java.io.InputStream;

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

        String[] categories = {
            "Burgers", "Desserts", "Drinks", "Fries", "Happy Meal"
        };
        String[] imagePaths = {
            "/images/burgers.png",
            "/images/desserts.png",
            "/images/drinks.png",
            "/images/fries.png",
            "/images/happy_meal.png"
        };

        for (int i = 0; i < categories.length; i++) {
            categoryPane.getChildren().add(
                createCategoryBox(categories[i], imagePaths[i])
            );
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
            System.err.println(" Could not find image: " + path);
            // transparent fallback pixel
            return new Image("data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGMA"
                + "AQAABQABDQottAAAAABJRU5ErkJggg==");
        }
        return new Image(is);
    }

    private void handleCategoryClick(String category) {
        System.out.println("Category selected: " + category);
        
    }

    /** Exposes the category grid as a JavaFX node */
    public Parent getView() {
        return categoryPane;
    }
}