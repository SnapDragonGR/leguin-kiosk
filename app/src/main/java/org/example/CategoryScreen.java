package org.example;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

import org.example.ui.SceneManager;

public class CategoryScreen {
    private final FlowPane categoryPane;
    private final BorderPane root;
    private final VBox mainContent;

    public CategoryScreen(BorderPane root) {
        this.root = root;

        // main content container
        mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.TOP_CENTER);

        // navigation buttons
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);

        Button homeButton = new Button("Home");
        homeButton.setOnAction(e -> SceneManager.getInstance().goHome());

        Label title = new Label("Menu Categories");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold");

        header.getChildren().addAll(homeButton, title);

        categoryPane = new FlowPane();
        categoryPane.setPadding(new Insets(20));
        categoryPane.setHgap(30);
        categoryPane.setVgap(30);
        categoryPane.setAlignment(Pos.CENTER);

        // items
        Map<String, String> displayToTable = new LinkedHashMap<>();
        displayToTable.put("Burgers",    "burger");
        displayToTable.put("Drinks",     "drinks");
        displayToTable.put("Fries",      "fries");
        displayToTable.put("Happy Meal", "meal");
        displayToTable.put("Desserts", "dessert");
        displayToTable.put("Meal", "meal");
        displayToTable.put("Nuggets", "nuggets");
        displayToTable.put("Sauce", "sauce");

        // item pictures
        Map<String, String> displayToImage = new LinkedHashMap<>();
        displayToImage.put("Burgers",    "/images/burgers.png");
        displayToImage.put("Drinks",     "/images/drinks.png");
        displayToImage.put("Fries",      "/images/fries.png");
        displayToImage.put("Happy Meal", "/images/happy_meal.png");
        displayToImage.put("Desserts", "/images/desserts.png");
        displayToImage.put("Meal", "/images/meal.png");
        displayToImage.put("Nuggets", "/images/nuggets.png");
        displayToImage.put("Sauce", "/images/sauce.png");

        DatabaseManager db = new DatabaseManager();
        Set<String> tables = db.getTableNames();

        // create, add category boxes for existing tables
        for (String displayName : displayToTable.keySet()) {
            String tableName = displayToTable.get(displayName);
            if (tables.contains(tableName)) {
                categoryPane.getChildren().add(
                    createCategoryBox(displayName, tableName, displayToImage.get(displayName))
                );
            }
        }

        mainContent.getChildren().addAll(header, categoryPane);

        Button backButton = new Button("<- Back");
        backButton.setOnAction(e -> SceneManager.getInstance().goBack());
        mainContent.getChildren().add(backButton);
    }

    private VBox createCategoryBox(String displayName, String tableName, String resourcePath) {
        Image img = loadImage(resourcePath);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(200);
        iv.setFitHeight(200);

        Label label = new Label(displayName);
        label.setStyle("-fx-font-size: 18px;");

        VBox box = new VBox(10, iv, label);
        box.setAlignment(Pos.CENTER);
        box.setStyle(
            "-fx-cursor: hand;"
          + "-fx-background-color: #f0f0f0;"
          + "-fx-background-radius: 8;"
          + "-fx-padding: 10;"
        );
        box.setOnMouseClicked(e -> handleCategoryClick(displayName, tableName));
        return box;
    }

    private Image loadImage(String path) {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            System.err.println("Could not find image: " + path);
            return new Image("data:image/png;base64,"
                + "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGMA"
                + "AQAABQABDQottAAAAABJRU5ErkJggg==");
        }
        return new Image(is);
    }

    private void handleCategoryClick(String displayName, String tableName) {
        ItemScreen items = new ItemScreen(displayName, tableName, root, mainContent);
        root.setCenter(items.getView());
    }

    public Parent getView() {
        return mainContent;
    }
}