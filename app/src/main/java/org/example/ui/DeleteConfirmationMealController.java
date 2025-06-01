package org.example.ui;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.example.*;
import static org.example.Babel.$;

public class DeleteConfirmationMealController {
	@FXML private Text confirmText;
	@FXML private Button cancelButton, confirmButton;
	@FXML private Label confirmDeleteLabel;

	private DatabaseManager databaseDAO;
	private RefreshableController parentController;
	private AdminMenuController.MealData mealData;

	public void initialize() {
		databaseDAO = new DatabaseManager();
		confirmDeleteLabel.setText($("Confirm Delete Meal"));
		cancelButton.setText($("Cancel"));
		confirmButton.setText($("Delete"));
	}

	public void setMealData(AdminMenuController.MealData mealData) {
		this.mealData = mealData;
		confirmText.setText(
			$("""
Are you sure you want to delete the meal ‘%s’?

This will also remove all associated products.""", mealData.getMeal$Name()));
	}

	public void setParentController(RefreshableController parentController) {
		this.parentController = parentController;
	}

	@FXML
	private void handleConfirm() {
		try {
			databaseDAO.deleteMealCompletely(mealData.getActualMealId());
			showInfo($("Success"), $("Meal deleted successfully!"));
			if (parentController != null)
				parentController.refreshTable();
			handleCancel();
		} catch (SQLException e) {
			showError($("Error"),
				$("Failed to delete meal: %s", e.getMessage()));
		}
	}

	@FXML
	private void handleCancel() {
		Stage stage = (Stage)confirmText.getScene().getWindow();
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