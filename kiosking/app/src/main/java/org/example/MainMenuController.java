package org.example;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainMenuController implements Initializable {

  @FXML private Label headerLabel;
  @FXML private Button viewButton;
  @FXML private Button editButton;
  private DatabaseDAO databaseDAO;

  @Override
  public void initialize(URL url, ResourceBundle rb) {
    databaseDAO = new DatabaseDAO();
  }

  @FXML
  private void handleViewButton(ActionEvent event) {
    try {
      List<Map<String, Object>> products = databaseDAO.getTableData("products");

      showAlert("View Products",
          "Products Retrieved",
          "Successfully loaded " + products.size() + " products.",
          Alert.AlertType.INFORMATION);
    } catch (SQLException e) {
      showAlert("Database Error",
          "Could not retrieve products",
          e.getMessage(),
          Alert.AlertType.ERROR);
    }
  }

  @FXML
  private void handleEditButton(ActionEvent event) {
    try {
      // Changed to open search window instead of direct edit
      URL fxmlLocation = getClass().getResource("/product_search.fxml");
      if (fxmlLocation == null) {
        throw new IOException("FXML file not found at: /product_search.fxml");
      }

      FXMLLoader loader = new FXMLLoader(fxmlLocation);
      Parent root = loader.load();

      Stage searchStage = new Stage();
      searchStage.setTitle("Search Products");
      searchStage.setScene(new Scene(root));
      searchStage.initModality(Modality.APPLICATION_MODAL);
      searchStage.initOwner(((Node)event.getSource()).getScene().getWindow());
      searchStage.show();

    } catch (IOException e) {
      showAlert("FXML Error",
          "Could not open search view",
          "Error: " + e.getMessage(),
          Alert.AlertType.ERROR);
      e.printStackTrace();
    }
  }

  // Universal alert method
  private void showAlert(String title, String header, String content, Alert.AlertType type) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(header);
    alert.setContentText(content);
    alert.showAndWait();
  }
}