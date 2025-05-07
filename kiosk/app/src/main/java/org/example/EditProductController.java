package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class EditProductController {

  @FXML private TextField idField;
  @FXML private TextField nameField;
  @FXML private TextField descField;
  @FXML private TextField priceField;

  private final DatabaseDAO_1 dao = new DatabaseDAO_1();

  @FXML
  private void onUpdateClicked() {
    try {
      // 1. Validate all inputs first
      if (idField.getText().trim().isEmpty() ||
          nameField.getText().trim().isEmpty() ||
          descField.getText().trim().isEmpty() ||
          priceField.getText().trim().isEmpty()) {

        showAlert("Error", "All fields are required");
        return;
      }

      // 2. Parse numbers (will throw NumberFormatException if invalid)
      int id = Integer.parseInt(idField.getText().trim());
      double price = Double.parseDouble(priceField.getText().trim());

      // 3. Prepare update data
      Map<String, Object> updatedData = new HashMap<>();
      updatedData.put("name", nameField.getText().trim());
      updatedData.put("description", descField.getText().trim());
      updatedData.put("price", price);

      // 4. Execute update (void method)
      dao.editProduct("products", "id", id, updatedData);

      // 5. If we get here, assume success
      showAlert("Success", "Product updated successfully");
      clearFields();

    } catch (NumberFormatException e) {
      showAlert("Input Error", "ID must be a whole number and Price must be a number");
    } catch (SQLException e) {
      showAlert("Database Error", "Failed to update: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void clearFields() {
    idField.clear();
    nameField.clear();
    descField.clear();
    priceField.clear();
  }

  private void showAlert(String title, String message) {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}