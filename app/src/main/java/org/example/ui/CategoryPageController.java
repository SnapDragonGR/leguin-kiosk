package org.example.ui;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Pair;

import org.example.DatabaseManager;
import org.example.Babel;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class CategoryPageController {
  @FXML
  private FlowPane categoryPane;

  @FXML
  public void initialize() {
    //loadCategories();
  }

  public void handleHome() {
    //SceneManager.getInstance().goHome();
  }

  @FXML
  private void handleBack() {
    //SceneManager.getInstance().goBack();
  }

  private void loadCategories() {
    Map<String, Pair<String, String>> displayToTable = new HashMap<>();
    displayToTable.put("Burgers", new Pair<>("Burger", "burger"));
    displayToTable.put("Drinks", new Pair<>("Drinks", "drinks"));
    displayToTable.put("Fries", new Pair<>("Fries", "fries"));
    displayToTable.put("Desserts", new Pair<>("Dessert", "dessert"));
    displayToTable.put("Meal", new Pair<>("Meal", "meal"));
    displayToTable.put("Nuggets", new Pair<>("Nuggets", "nuggets"));
    displayToTable.put("Sauce", new Pair<>("Sauce", "sauce"));

    Map<String, String> displayToImage = new HashMap<>();
    displayToImage.put("Burgers", "/images/burgers.png");
    displayToImage.put("Drinks", "/images/drinks.png");
    displayToImage.put("Fries", "/images/fries.png");
    displayToImage.put("Desserts", "/images/desserts.png");
    displayToImage.put("Meal", "/images/meal.png");
    displayToImage.put("Nuggets", "/images/nuggets.png");
    displayToImage.put("Sauce", "/images/sauce.png");

    DatabaseManager db = new DatabaseManager();
    Set<String> tables = db.getTableNames();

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

  private VBox createCategoryBox(String displayName, String titleName, String tableName, String resourcePath) {
    Image img = loadImage(resourcePath);
    ImageView iv = new ImageView(img);
    iv.setFitWidth(200);
    iv.setFitHeight(200);

    Label label = new Label(displayName);
    label.setStyle("-fx-font-size: 18px;");

    VBox box = new VBox(10, iv, label);
    box.setAlignment(Pos.CENTER);
    box.setStyle(
            "-fx-cursor: hand;" +
            "-fx-background-color: #f0f0f0;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10;"
    );
    box.setOnMouseClicked(e -> handleCategoryClick(titleName, tableName));
    return box;
  }

  private void handleCategoryClick(String titleName, String tableName) {
    //SceneManager.getInstance().goToItemScreen(titleName, tableName);
  }
}
