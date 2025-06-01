package org.example.ui;

import java.sql.SQLException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Alert.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.example.*;
import static org.example.Babel.$;

public class DeleteConfirmationController {
	@FXML private Button confirmButton, cancelButton;
	@FXML private Label confirmDeleteLabel;
	@FXML private Text confirmText;

	private String tableName;
	private int productId;
	private DatabaseManager dao = new DatabaseManager();
	private ProductSearchController parentController;

	public void initData(String tableName, int id, String productName) {
		this.tableName = tableName;
		this.productId = id;
		confirmDeleteLabel.setText($("Confirm Delete"));
		confirmButton.setText("Delete");
		cancelButton.setText("Cancel");
		confirmText.setText(
			$("Are you sure you want to delete ‘%s’ (ID: %d)?", productName, id));
	}

	public void setParentController(ProductSearchController parentController) {
		this.parentController = parentController;
	}

	@FXML
	private void handleConfirm() {
		try {
			// Execute deletion
			dao.deleteProduct(tableName, tableName + "_id", productId);

			showSuccessDialog($("Product deleted successfully!"));
			if (parentController != null)
				parentController.refreshTable();

			// Close the dialog
			Stage stage = (Stage)confirmButton.getScene().getWindow();
			stage.close();
		} catch (SQLException e) {
			showErrorDialog($("Failed to delete product: %s", e.getMessage()));
		}
	}

	@FXML
	private void handleCancel(ActionEvent event) {
		Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		stage.close();
	}

	private void showErrorDialog(String message) {
		Alert a = new Alert(AlertType.ERROR);
		a.setTitle($("Error"));
		a.setHeaderText($("Delete Operation Failed"));
		a.setContentText(message);
		a.showAndWait();
	}

	private void showSuccessDialog(String message) {
		Alert a = new Alert(AlertType.INFORMATION);
		a.setTitle($("Success"));
		a.setHeaderText($("Delete Operation Completed"));
		a.setContentText(message);
		a.showAndWait();
	}
}