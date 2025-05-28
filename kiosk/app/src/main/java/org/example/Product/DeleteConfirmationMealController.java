package org.example.Product;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.Product.DatabaseDAO_1;

import java.sql.SQLException;

public class DeleteConfirmationMealController {

  @FXML private Text confirmText;
  @FXML private Button confirmButton;

  private DatabaseDAO_1 databaseDAO;
  private org.example.MealSearchController.MealData mealData;
  private org.example.MealSearchController parentController;

  public void initialize() {
    databaseDAO = new DatabaseDAO_1();
  }

  public void setMealData(org.example.MealSearchController.MealData mealData) {
    this.mealData = mealData;
    confirmText.setText("Are you sure you want to delete the meal '" +
        mealData.getMealName() + "'?\n\nThis will also remove all associated products.");
  }

  public void setParentController(org.example.MealSearchController parentController) {
    this.parentController = parentController;
  }

  @FXML
  private void handleConfirm() {
    try {
      databaseDAO.deleteMealCompletely(mealData.getActualMealId());

      showInfo("Success", "Meal deleted successfully.");

      if (parentController != null) {
        parentController.refreshTable();
      }

      handleCancel();

    } catch (SQLException e) {
      showError("Deletion Error", "Failed to delete meal: " + e.getMessage());
    }
  }

  @FXML
  private void handleCancel() {
    Stage stage = (Stage) confirmText.getScene().getWindow();
    stage.close();
  }

  private void showError(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  private void showInfo(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}