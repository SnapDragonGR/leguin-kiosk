package org.example.ui;

import javafx.fxml.FXML;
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
}
