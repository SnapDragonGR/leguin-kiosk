package org.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class EditProductController {

  @FXML private TextField idField;
  @FXML private TextField nameField;
  @FXML private TextField descField;
  @FXML private TextField priceField;

  private final DatabaseDAO dao = new DatabaseDAO();
  private int productId;

  /**
   * Initialize the controller with product data
   */
  public void initData(int id, String name, String description, double price) {
    this.productId = id;
    idField.setText(String.valueOf(id));
    nameField.setText(name);
    descField.setText(description);
    priceField.setText(String.valueOf(price));
  }

  @FXML
  private void onUpdateClicked() {
    try {
      // 1. Validate all inputs first
      if (nameField.getText().trim().isEmpty() ||
          descField.getText().trim().isEmpty() ||
          priceField.getText().trim().isEmpty()) {

        showAlert("Error", "All fields are required");
        return;
      }

      // 2. Parse numbers (will throw NumberFormatException if invalid)
      double price = Double.parseDouble(priceField.getText().trim());

      // 3. Prepare update data
      Map<String, Object> updatedData = new HashMap<>();
      updatedData.put("name", nameField.getText().trim());
      updatedData.put("description", descField.getText().trim());
      updatedData.put("price", price);

      // 4. Execute update (void method)
      dao.editProduct("products", "id", productId, updatedData);

      // 5. If we get here, assume success
      showAlert("Success", "Product updated successfully");

      // 6. Close the window after successful update
      Stage stage = (Stage) idField.getScene().getWindow();
      stage.close();

    } catch (NumberFormatException e) {
      showAlert("Input Error", "Price must be a valid number");
    } catch (SQLException e) {
      showAlert("Database Error", "Failed to update: " + e.getMessage());
      e.printStackTrace();
    }
  }

  @FXML
  private void onCancelClicked(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  private void showAlert(String title, String message) {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}