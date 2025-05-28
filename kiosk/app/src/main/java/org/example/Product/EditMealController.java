package org.example.Product;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.Product.DatabaseDAO_1;

import java.sql.SQLException;

public class EditMealController {

  @FXML private TextField idField;
  @FXML private TextField nameField;
  @FXML private TextField nameSwedishField;
  @FXML private TextArea descField;
  @FXML private TextArea descSwedishField;
  @FXML private TextField priceField;
  @FXML private TextField stockField;
  @FXML private TextField dietField;
  @FXML private CheckBox kidsSizeCheckBox;

  private DatabaseDAO_1 databaseDAO;
  private org.example.MealSearchController.MealData mealData;
  private org.example.MealSearchController parentController;

  public void initialize() {
    databaseDAO = new DatabaseDAO_1();
  }

  public void setMealData(org.example.MealSearchController.MealData mealData) {
    this.mealData = mealData;
    populateFields();
  }

  public void setParentController(org.example.MealSearchController parentController) {
    this.parentController = parentController;
  }

  private void populateFields() {
    idField.setText(mealData.getMealId());
    nameField.setText(mealData.getMealName());
    nameSwedishField.setText(mealData.getMealNameSwedish());
    descField.setText(mealData.getMealDescription());
    descSwedishField.setText(mealData.getMealDescriptionSwedish());
    priceField.setText(String.valueOf(mealData.getActualMealPrice()));
    stockField.setText(String.valueOf(mealData.getActualMealStock()));
    dietField.setText(mealData.getMealDietRestriction());
    kidsSizeCheckBox.setSelected(mealData.isKidsSizeMeal());
  }

  @FXML
  private void onUpdateClicked() {
    if (!validateFields()) {
      return;
    }

    try {
      databaseDAO.updateMeal(
          mealData.getActualMealId(),
          nameField.getText().trim(),
          nameSwedishField.getText().trim(),
          descField.getText().trim(),
          descSwedishField.getText().trim(),
          Double.parseDouble(priceField.getText().trim()),
          Integer.parseInt(stockField.getText().trim()),
          dietField.getText().trim(),
          null, // No image update in this simple version
          kidsSizeCheckBox.isSelected()
      );

      showInfo("Success", "Meal updated successfully.");

      if (parentController != null) {
        parentController.refreshTable();
      }

      onCancelClicked();

    } catch (SQLException e) {
      showError("Update Error", "Failed to update meal: " + e.getMessage());
    } catch (NumberFormatException e) {
      showError("Invalid Input", "Please check price and stock values.");
    }
  }

  private boolean validateFields() {
    if (nameField.getText().trim().isEmpty()) {
      showError("Validation Error", "Meal name is required.");
      return false;
    }

    try {
      double price = Double.parseDouble(priceField.getText().trim());
      if (price < 0) {
        showError("Validation Error", "Price must be positive.");
        return false;
      }
    } catch (NumberFormatException e) {
      showError("Validation Error", "Please enter a valid price.");
      return false;
    }

    try {
      int stock = Integer.parseInt(stockField.getText().trim());
      if (stock < 0) {
        showError("Validation Error", "Stock must be positive.");
        return false;
      }
    } catch (NumberFormatException e) {
      showError("Validation Error", "Please enter a valid stock number.");
      return false;
    }

    return true;
  }

  @FXML
  private void onCancelClicked() {
    Stage stage = (Stage) nameField.getScene().getWindow();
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