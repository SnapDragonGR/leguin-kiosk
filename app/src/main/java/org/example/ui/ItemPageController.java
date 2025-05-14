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
}
