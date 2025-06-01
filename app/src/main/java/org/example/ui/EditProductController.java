package org.example.ui;

import java.io.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import org.example.*;

import java.net.URL;
import java.util.ResourceBundle;

public class EditProductController implements Initializable {
	@FXML private Label selectedFileLabel, imageStatusLabel;
	@FXML private TextField descField, descSwedishField;
	@FXML private TextField dietField, idField, nameField, nameSwedishField,
			priceField, stockField, sizeField;
	@FXML private ChoiceBox<String> categoryField;
	@FXML private ImageView imageView; // Add this

	private int productId;
	private String tableName;
	private File currentImageFile;
	private byte[] imageBytes; // For storing image bytes
	private boolean imageChanged = false; // Track if image was changed
	private final DatabaseManager dao = new DatabaseManager();
	private AdminMenuController parentController;

	// Product categories - same as AddProductController
	private final ObservableList<String> categories = FXCollections.observableArrayList(
			"bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
			"drink", "fries", "meal", "meal_burger", "meal_drink", "meal_fries",
			"meal_nugget", "meal_sauce", "meat", "nugget", "sauce", "vegetable"
	);

	private final String[] dietOptions = {"None", "Vegetarian", "Vegan", "Gluten-Free", "Lactose-Free", "Halal", "Kosher", "Sugar Free"};
	private final String[] sizeOptions = {"S", "M", "Std", "L", "XL"};

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		categoryField.setItems(categories);
		dietField.setPromptText("e.g., Vegetarian, Vegan, Gluten-Free");
		sizeField.setPromptText("e.g., Small, Medium, Standard, Large, Extra Large");
	}

	public void initData(String tableName, int id, String name, String nameSwedish,
						 String description, String descriptionSwedish,
						 int price, int stock, String dietRestriction)
	{
		this.tableName = tableName;
		this.productId = id;

		categoryField.setValue(tableName);
		idField.setText(String.valueOf(id));
		nameField.setText(name);
		nameSwedishField.setText(nameSwedish);
		descField.setText(description);
		descSwedishField.setText(descriptionSwedish);
		priceField.setText(String.valueOf(price));
		stockField.setText(String.valueOf(stock));
		dietField.setText(dietRestriction);

		// Load existing image
		loadProductImage();
	}

	public void initData(String tableName, int id, String name, String nameSwedish,
						 String description, String descriptionSwedish,
						 int price, int stock, String dietRestriction, String size)
	{
		initData(tableName, id, name, nameSwedish, description, descriptionSwedish,
				price, stock, dietRestriction);
		sizeField.setText(size != null ? size : "");
	}

	private void loadProductImage() {
		try {
			// Try to load image from database
			Map<String, Object> productData = dao.getRecordById(tableName, tableName + "_id", productId);

			if (productData != null) {
				byte[] existingImageBytes = (byte[]) productData.get(tableName + "_image");

				if (existingImageBytes != null && existingImageBytes.length > 0) {
					System.out.println("Found image data for product. Size: " + existingImageBytes.length + " bytes");

					ByteArrayInputStream bis = new ByteArrayInputStream(existingImageBytes);
					Image image = new Image(bis);

					if (!image.isError()) {
						imageView.setImage(image);
						imageBytes = existingImageBytes;
						imageStatusLabel.setText("Current image loaded");
						System.out.println("Product image loaded successfully");
					} else {
						System.err.println("Error creating JavaFX Image from byte array");
						imageStatusLabel.setText("Error loading image");
					}
				} else {
					System.out.println("No image data found for this product");
					imageStatusLabel.setText("No image");
					imageView.setImage(null);
				}
			}
		} catch (Exception e) {
			System.err.println("Failed to load product image: " + e.getMessage());
			e.printStackTrace();
			imageStatusLabel.setText("Error loading image");
		}
	}

	@FXML
	private void handleFileClick(ActionEvent event) {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Select Product Image");
		fileChooser.getExtensionFilters().addAll(
				new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
		);

		Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		File selectedFile = fileChooser.showOpenDialog(stage);

		if (selectedFile != null) {
			if (selectedFile.length() > 50_000_000) {
				showAlert("Error", "File too large. Maximum size is 50MB.", AlertType.ERROR);
				return;
			}

			try (FileInputStream fis = new FileInputStream(selectedFile);
				 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

				byte[] buf = new byte[1024];
				int bytesRead;
				while ((bytesRead = fis.read(buf)) != -1) {
					bos.write(buf, 0, bytesRead);
				}

				imageBytes = bos.toByteArray();
				currentImageFile = selectedFile;
				imageChanged = true;

				// Display image preview
				Image image = new Image(new FileInputStream(selectedFile));
				imageView.setImage(image);
				imageStatusLabel.setText("New image selected");

				System.out.println("New image selected: " + selectedFile.getAbsolutePath());

			} catch (IOException e) {
				showAlert("Image Error", "Could not load image: " + e.getMessage(), AlertType.ERROR);
			}
		}
	}

	public void setParentController(AdminMenuController parentController) {
		this.parentController = parentController;
	}

	@FXML
	private void onUpdateClicked() {
		try {
			// Validate all inputs first
			if (nameField.getText().trim().isEmpty()
					|| nameSwedishField.getText().trim().isEmpty()
					|| descField.getText().trim().isEmpty()
					|| descSwedishField.getText().trim().isEmpty()
					|| priceField.getText().trim().isEmpty()
					|| stockField.getText().trim().isEmpty())
			{
				showAlert("Error", "Required fields cannot be empty", AlertType.WARNING);
				return;
			}

			// Parse numbers
			int price = Integer.parseInt(priceField.getText().trim());
			int stock = Integer.parseInt(stockField.getText().trim());

			if (price <= 0) {
				showAlert("Input Error", "Price must be greater than zero.", AlertType.ERROR);
				return;
			}

			if (stock < 0) {
				showAlert("Input Error", "Stock cannot be negative.", AlertType.ERROR);
				return;
			}

			// Prepare update data
			Map<String, Object> updatedData = new HashMap<>();
			updatedData.put(tableName + "_name", nameField.getText().trim());
			updatedData.put(tableName + "_name_swedish", nameSwedishField.getText().trim());
			updatedData.put(tableName + "_description", descField.getText().trim());
			updatedData.put(tableName + "_description_swedish", descSwedishField.getText().trim());
			updatedData.put(tableName + "_price", price);
			updatedData.put(tableName + "_stock", stock);
			updatedData.put(tableName + "_diet_restriction", dietField.getText().trim());

			// Add size if it's not empty
			String size = sizeField.getText().trim();
			if (!size.isEmpty()) {
				updatedData.put(tableName + "_size", size);
			}

			// Include image data if changed
			if (imageChanged && imageBytes != null) {
				updatedData.put(tableName + "_image", imageBytes);
			}

			// Execute update
			dao.updateProductData(tableName, tableName + "_id", productId, updatedData);

			showAlert("Success", "Product updated successfully", AlertType.INFORMATION);

			// Refresh parent table if available
			if (parentController != null) {
				parentController.refreshProductTable();
			}

			// Close the window
			Stage stage = (Stage)idField.getScene().getWindow();
			stage.close();

		} catch (NumberFormatException e) {
			showAlert("Input Error", "Price and Stock must be valid numbers", AlertType.ERROR);
		} catch (SQLException e) {
			showAlert("Database Error", "Failed to update: " + e.getMessage(), AlertType.ERROR);
			e.printStackTrace();
		}
	}

	@FXML
	private void onCancelClicked(ActionEvent event) {
		Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
		stage.close();
	}

	@FXML
	private void handleDietOptions(ActionEvent event) {
		Stage dietOptionsStage = new Stage();
		dietOptionsStage.setTitle("Diet Restriction Options");

		VBox vbox = new VBox(10);
		vbox.setPadding(new Insets(20));

		for (String option : dietOptions) {
			Button btn = new Button(option);
			btn.setPrefWidth(200);
			btn.setOnAction(e -> {
				dietField.setText(option);
				dietOptionsStage.close();
			});
			vbox.getChildren().add(btn);
		}

		Scene scene = new Scene(vbox);
		dietOptionsStage.setScene(scene);
		dietOptionsStage.initModality(Modality.WINDOW_MODAL);
		dietOptionsStage.initOwner(((Node)event.getSource()).getScene().getWindow());
		dietOptionsStage.showAndWait();
	}

	@FXML
	private void handleSizeOptions(ActionEvent event) {
		Stage sizeOptionsStage = new Stage();
		sizeOptionsStage.setTitle("Size Options");

		VBox vbox = new VBox(10);
		vbox.setPadding(new Insets(20));

		for (String option : sizeOptions) {
			Button btn = new Button(option);
			btn.setPrefWidth(200);
			btn.setOnAction(e -> {
				sizeField.setText(option);
				sizeOptionsStage.close();
			});
			vbox.getChildren().add(btn);
		}

		Scene scene = new Scene(vbox);
		sizeOptionsStage.setScene(scene);
		sizeOptionsStage.initModality(Modality.WINDOW_MODAL);
		sizeOptionsStage.initOwner(((Node)event.getSource()).getScene().getWindow());
		sizeOptionsStage.showAndWait();
	}

	private void showAlert(String title, String message, AlertType type) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}
}