package org.example.ui;

import java.io.File;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.example.*;

public class EditProductController {
	@FXML private Label selectedFileLabel;
	@FXML private TextArea descField, descSwedishField;
	@FXML private TextField dietField, idField, nameField, nameSwedishField,
		priceField, stockField;

	private int productId;
	private String tableName;
	private File currentImageFile;
	private final DatabaseManager dao = new DatabaseManager();
	private ProductSearchController parentController;

	/**
	 * Initialize the controller with product data
	 */
	public void initData(String tableName, int id, String name, String nameSwedish,
		String description, String descriptionSwedish,
		int price, int stock, String dietRestriction)
	{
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
        selectedFileLabel.setText("No file selected");
	}

	public void setParentController(ProductSearchController parentController) {
		this.parentController = parentController;
	}

	@FXML
	private void onUpdateClicked() {
		try {
			// 1. Validate all inputs first
			if (nameField.getText().trim().isEmpty()
				|| nameSwedishField.getText().trim().isEmpty()
				|| descField.getText().trim().isEmpty()
				|| descSwedishField.getText().trim().isEmpty()
				|| priceField.getText().trim().isEmpty()
				|| stockField.getText().trim().isEmpty())
			{
				showAlert("Error", "Required fields cannot be empty", AlertType.INFORMATION);
				return;
			}

			// 2. Parse numbers (will throw NumberFormatException if invalid)
			int price = Integer.parseInt(priceField.getText().trim());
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

			String name = nameField.getText().trim();

			if (currentImageFile != null) {
				dao.saveItemPicToDB(name, tableName, currentImageFile.getAbsolutePath());
				dao.loadItemPics(tableName, name);
			}

			// 5. If we get here, assume success
			showAlert("Success", "Product updated successfully",
				AlertType.INFORMATION);

			// 6. Refresh parent table if available
			if (parentController != null)
				parentController.refreshTable();

			// 7. Close the window after successful update
			Stage stage = (Stage)idField.getScene().getWindow();
			stage.close();

		} catch (NumberFormatException e) {
			showAlert("Input Error",
				"Price must be a valid number and Stock must be a whole number",
				AlertType.ERROR);
		} catch (SQLException e) {
			showAlert("Database Error", "Failed to update: " + e.getMessage(),
				AlertType.ERROR);
			e.printStackTrace();
		}
	}

	@FXML
	private void onCancelClicked(ActionEvent event) {
		Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		stage.close();
	}

	private void showAlert(String title, String message, AlertType type) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	@FXML
	private void handleFileClick(ActionEvent event) {
		final FileChooser fileChooser = new FileChooser();

		fileChooser.setTitle("Select image");
		fileChooser.getExtensionFilters().addAll(
			new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
		);

		Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		File selectedFile = fileChooser.showOpenDialog(stage);

		if (selectedFile != null) {
			// Check max size 50 MB
			if (selectedFile.length() > 50_000_000) {
				showAlert("Error", "File too large. Maximum size is 50MB.",
					Alert.AlertType.ERROR);
				throw new IllegalArgumentException("Error file too large");
			}

			currentImageFile = selectedFile;

			selectedFileLabel.setText("Selected: " + selectedFile.getName());
			System.out.println("Selected file: " + selectedFile.getAbsolutePath());
		}
	}
}