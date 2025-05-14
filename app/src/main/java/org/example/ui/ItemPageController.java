package org.example.ui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.*;
import javafx.geometry.Pos;
import org.example.*;


public class ItemPageController {
  @FXML private VBox mainContainer;
  @FXML private Label titleLabel;
  @FXML private TextField searchField;
  @FXML private FlowPane itemPane;

  private String tableName;
  private String displayName;

  public void initialize() {
    //searchField.textProperty().addListener((obs, oldVal, newVal) -> {filterItems(newVal);});
  }

  public void setupScreen(String displayName, String tableName) {
    this.displayName = displayName;
    this.tableName = tableName;

    Babel b = Babel.getInstance();
    titleLabel.setText(b.T(displayName + " Menu"));

    //loadItems();
  }

  @FXML
  private void handleSearch() {
    //filterItems(searchField.getText());
    System.out.println("Search button clicked");
  }

  @FXML
  private void handleBack() {
    SceneManager.getInstance().goBack();
  }

  @FXML
  private void handleHome() {
    SceneManager.getInstance().goHome();
  }

  private void handleItemClick(Item item) {
    // implements item details view
  }
}
