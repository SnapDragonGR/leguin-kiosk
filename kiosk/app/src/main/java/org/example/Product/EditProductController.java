package org.example.Product;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextArea;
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
  @FXML private TextField nameSwedishField;
  @FXML private TextArea descField;
  @FXML private TextArea descSwedishField;
  @FXML private TextField priceField;
  @FXML private TextField stockField;
  @FXML private TextField dietField;

  private final DatabaseDAO_1 dao = new DatabaseDAO_1();
  private String tableName;
  private int productId;
  private ProductSearchController parentController;

  /**
   * Initialize the controller with product data
   */
  public void initData(String tableName, int id, String name, String nameSwedish,
                       String description, String descriptionSwedish,
                       double price, int stock, String dietRestriction) {
    this.tableName = tableName;
    this.productId = id;
    idField.setText(String.valueOf(id));
    nameField.setText(name);
    nameSwedishField.setText(nameSwedish);
    descField.setText(description);
    descSwedishField.setText(descriptionSwedish);
    priceField.setText(String.valueOf(price));
    stockField.setText(String.valueOf(stock));
    dietField.setText(dietRestriction);
  }

  public void setParentController(ProductSearchController parentController) {
    this.parentController = parentController;
  }

  @FXML
  private void onUpdateClicked() {
    try {
      // 1. Validate all inputs first
      if (nameField.getText().trim().isEmpty() ||
          nameSwedishField.getText().trim().isEmpty() ||
          descField.getText().trim().isEmpty() ||
          descSwedishField.getText().trim().isEmpty() ||
          priceField.getText().trim().isEmpty() ||
          stockField.getText().trim().isEmpty()) {

        showAlert("Error", "Required fields cannot be empty");
        return;
      }

      // 2. Parse numbers (will throw NumberFormatException if invalid)
      double price = Double.parseDouble(priceField.getText().trim());
      int stock = Integer.parseInt(stockField.getText().trim());

      // 3. Prepare update data
      Map<String, Object> updatedData = new HashMap<>();
      updatedData.put(tableName + "_name", nameField.getText().trim());
      updatedData.put(tableName + "_name_swedish", nameSwedishField.getText().trim());
      updatedData.put(tableName + "_description", descField.getText().trim());
      updatedData.put(tableName + "_description_swedish", descSwedishField.getText().trim());
      updatedData.put(tableName + "_price", price);
      updatedData.put(tableName + "_stock", stock);
      updatedData.put(tableName + "_diet_restriction", dietField.getText().trim());

      // 4. Execute update
      dao.updateProductData(tableName, tableName + "_id", productId, updatedData);

      // 5. If we get here, assume success
      showAlert("Success", "Product updated successfully");

      // 6. Refresh parent table if available
      if (parentController != null) {
        parentController.refreshTable();
      }

      // 7. Close the window after successful update
      Stage stage = (Stage) idField.getScene().getWindow();
      stage.close();

    } catch (NumberFormatException e) {
      showAlert("Input Error", "Price must be a valid number and Stock must be a whole number");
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