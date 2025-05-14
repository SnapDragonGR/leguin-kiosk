package org.example;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.Pair;

public class CategoryScreen {
    private final FlowPane categoryPane;
    private final BorderPane root;
    private final cart sharedCart;

    public CategoryScreen(BorderPane root, cart sharedCart) {
        this.root = root;
        this.sharedCart = sharedCart;
        categoryPane = new FlowPane();
        categoryPane.setPadding(new Insets(20));
        categoryPane.setHgap(30);
        categoryPane.setVgap(30);
        categoryPane.setAlignment(Pos.CENTER);

        // items
        Map<String, Pair<String, String>> displayToTable = new HashMap<>();
        displayToTable.put("Burgers",  new Pair<>("Burger",  "burger"));
        displayToTable.put("Drinks",   new Pair<>("Drinks",  "drink"));
        displayToTable.put("Fries",    new Pair<>("Fries",   "fries"));
        displayToTable.put("Desserts", new Pair<>("Dessert", "dessert"));
        displayToTable.put("Meal",     new Pair<>("Meal",    "meal"));
        displayToTable.put("Nuggets",  new Pair<>("Nuggets", "nugget"));
        displayToTable.put("Sauce",    new Pair<>("Sauce",   "sauce"));

        // item pictures
        Map<String, String> displayToImage = new HashMap<>();
        displayToImage.put("Burgers",  "/images/burgers.png");
        displayToImage.put("Drinks",   "/images/drinks.png");
        displayToImage.put("Fries",    "/images/fries.png");
        displayToImage.put("Desserts", "/images/desserts.png");
        displayToImage.put("Meal",     "/images/meal.png");
        displayToImage.put("Nuggets",  "/images/nuggets.png");
        displayToImage.put("Sauce",    "/images/sauce.png");

        DatabaseManager db = new DatabaseManager();
        Set<String> tables = db.getTableNames();

        // create, add category boxes for existing tables
        for (String displayName : displayToTable.keySet()) {
			Pair<String, String> p = displayToTable.get(displayName);
            if (tables.contains(p.getValue())) {
                categoryPane.getChildren().add(
                    createCategoryBox(
						displayName,
						p.getKey(),
						p.getValue(),
						displayToImage.get(displayName)
					)
                );
            }
        }
    }

    private VBox createCategoryBox(String displayName, String titleName,
	                               String tableName, String resourcePath)
	{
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
        box.setOnMouseClicked(e -> handleCategoryClick(titleName, tableName));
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

    private void handleCategoryClick(String titleName, String tableName) {
        ItemScreen items = new ItemScreen(titleName, tableName, root, categoryPane, sharedCart);
        root.setCenter(items.getView());
    }

    public Parent getView() {
        return categoryPane;
    }
}