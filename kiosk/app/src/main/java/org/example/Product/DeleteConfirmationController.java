package org.example.Product;

import java.sql.SQLException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.Product.DatabaseDAO_1;
import org.example.Product.ProductSearchController;

public class DeleteConfirmationController {

  @FXML private Text confirmText;
  @FXML private Button confirmButton;

  private String tableName;
  private int productId;
  private DatabaseDAO_1 dao = new DatabaseDAO_1();
  private ProductSearchController parentController;

  public void initData(String tableName, int id, String productName) {
    this.tableName = tableName;
    this.productId = id;
    confirmText.setText("Are you sure you want to delete \"" + productName + "\" (ID: " + id + ")?");
  }

  public void setParentController(ProductSearchController parentController) {
    this.parentController = parentController;
  }

  @FXML
  private void handleConfirm() {
    try {
      // Execute deletion
      dao.deleteProduct(tableName, tableName + "_id", productId);

      // Show success message
      showSuccessDialog("Product deleted successfully!");

      // Refresh parent table if available
      if (parentController != null) {
        parentController.refreshTable();
      }

      // Close the dialog
      Stage stage = (Stage) confirmButton.getScene().getWindow();
      stage.close();

    } catch (SQLException e) {
      showErrorDialog("Failed to delete product: " + e.getMessage());
    }
  }

  @FXML
  private void handleCancel(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  private void showErrorDialog(String message) {
    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
        javafx.scene.control.Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText("Delete Operation Failed");
    alert.setContentText(message);
    alert.showAndWait();
  }

  private void showSuccessDialog(String message) {
    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
        javafx.scene.control.Alert.AlertType.INFORMATION);
    alert.setTitle("Success");
    alert.setHeaderText("Operation Completed");
    alert.setContentText(message);
    alert.showAndWait();
  }
}