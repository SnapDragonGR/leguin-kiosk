package org.example.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import org.example.*;
import org.example.ui.*;

public class EditMealController {
	@FXML private CheckBox kidsSizeCheckBox;
	@FXML private TextArea descField;
	@FXML private TextArea descSwedishField;
	@FXML private TextField dietField;
	@FXML private TextField idField;
	@FXML private TextField nameField;
	@FXML private TextField nameSwedishField;
	@FXML private TextField priceField;
	@FXML private TextField stockField;

	private DatabaseManager databaseDAO;
	private RefreshableController parentController;
	private MealSearchController.MealData mealData;

	public void initialize() {
		databaseDAO = new DatabaseManager();
	}

	public void setMealData(MealSearchController.MealData mealData) {
		this.mealData = mealData;
		populateFields();
	}

	public void setParentController(RefreshableController parentController) {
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
				Integer.parseInt(priceField.getText().trim()),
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
			int price = Integer.parseInt(priceField.getText().trim());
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