package org.example.Product;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainAdminController implements Initializable {

  @FXML private TabPane mainTabPane;
  @FXML private Tab productsTab;
  @FXML private Tab mealsTab;
  @FXML private AnchorPane productsContent;
  @FXML private AnchorPane mealsContent;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    loadProductsTab();
    loadMealsTab();
  }

  private void loadProductsTab() {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/product_search.fxml"));
      Node productSearchPane = loader.load(); // Changed from AnchorPane to Node

      // Make the loaded content fill the tab
      AnchorPane.setTopAnchor(productSearchPane, 0.0);
      AnchorPane.setBottomAnchor(productSearchPane, 0.0);
      AnchorPane.setLeftAnchor(productSearchPane, 0.0);
      AnchorPane.setRightAnchor(productSearchPane, 0.0);

      productsContent.getChildren().clear();
      productsContent.getChildren().add(productSearchPane);

    } catch (IOException e) {
      System.err.println("Error loading Products tab: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void loadMealsTab() {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/MealSearch.fxml"));
      Node mealSearchPane = loader.load(); // Changed from AnchorPane to Node

      // Make the loaded content fill the tab
      AnchorPane.setTopAnchor(mealSearchPane, 0.0);
      AnchorPane.setBottomAnchor(mealSearchPane, 0.0);
      AnchorPane.setLeftAnchor(mealSearchPane, 0.0);
      AnchorPane.setRightAnchor(mealSearchPane, 0.0);

      mealsContent.getChildren().clear();
      mealsContent.getChildren().add(mealSearchPane);

    } catch (IOException e) {
      System.err.println("Error loading Meals tab: " + e.getMessage());
      e.printStackTrace();
    }
  }
}