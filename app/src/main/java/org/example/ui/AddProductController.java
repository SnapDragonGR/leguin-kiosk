package org.example.ui;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import org.example.*;

public class AddProductController implements Initializable {
	@FXML private TextField nameField, swNameField, priceField, dietField,
			stockField, descField, sizeField, swDescField, breadIdField;
	@FXML private Label selectedFileLabel;
	@FXML private ChoiceBox<String> categoryField;

	private File currentImageFile;
	private final DatabaseManager dao = new DatabaseManager();

	// Product categories
	private final ObservableList<String> categories = FXCollections.observableArrayList(
			"bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
			"drink", "fries", "meat", "nugget", "sauce", "vegetable"
	);

	private final String[] dietOptions = {"None", "Vegetarian", "Vegan", "Gluten-Free", "Lactose-Free", "Halal", "Kosher", "Sugar Free"};
	// Size in DB is VarChar 3
	private final String[] sizeOptions = {"S", "M", "Std", "L", "XL"};

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		// Set up the category choice box
		categoryField.setItems(categories);
		categoryField.setValue("burger"); // Default value

		// Set up tooltips for fields
		dietField.setPromptText("e.g., Vegetarian, Vegan, Gluten-Free");
		sizeField.setPromptText("e.g., Small, Medium, Standard, Large, Extra Large");

		// Add listener to category field to handle automatic bread_id selection
		categoryField.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			if ("burger".equals(newValue)) {
				breadIdField.setText("1");
			} else {
				breadIdField.clear(); // Clear bread_id for non-burger categories
			}
		});

		// Set initial bread_id to 1 since default category is "burger"
		breadIdField.setText("1");
	}

	@FXML
	private void handleAddProduct(ActionEvent event) {
		try {
			// Input validation
			if (isAnyFieldEmpty()) {
				showAlert("Input Error", "All fields are required.", Alert.AlertType.ERROR);
				return;
			}
			// Retrieve the input values from the text fields
			String name = nameField.getText().trim();
			String swName = swNameField.getText().trim();
			String category = categoryField.getValue();
			// Parse numeric values
			int price, stock, breadId = 0;
			try {
				price = Integer.parseInt(priceField.getText().trim());
				if (price <= 0) {
					showAlert("Input Error", "Price must be greater than zero.", Alert.AlertType.ERROR);
					return;
				}
			} catch (NumberFormatException e) {
				showAlert("Input Error", "Please enter a valid number for price.", Alert.AlertType.ERROR);
				return;
			}
			try {
				stock = Integer.parseInt(stockField.getText().trim());
				if (stock < 0) {
					showAlert("Input Error", "Stock cannot be negative.", Alert.AlertType.ERROR);
					return;
				}
			} catch (NumberFormatException e) {
				showAlert("Input Error", "Please enter a valid number for stock.", Alert.AlertType.ERROR);
				return;
			}
			// Parse bread_id if provided (especially for burgers)
			if ("burger".equals(category)) {
				try {
					if (!breadIdField.getText().trim().isEmpty()) {
						breadId = Integer.parseInt(breadIdField.getText().trim());
						if (breadId <= 0) {
							showAlert("Input Error", "Bread ID must be greater than zero for burgers.", Alert.AlertType.ERROR);
							return;
						}
					} else {
						showAlert("Input Error", "Bread ID is required for burgers.", Alert.AlertType.ERROR);
						return;
					}
				} catch (NumberFormatException e) {
					showAlert("Input Error", "Please enter a valid number for bread ID.", Alert.AlertType.ERROR);
					return;
				}
			}
			String diet = dietField.getText().trim();
			String desc = descField.getText().trim();
			String size = sizeField.getText().trim();
			String swDesc = swDescField.getText().trim();

			// Create product object
			Product newProduct = new Product(0, name, swName, price, diet, stock, desc, size, swDesc);

			// Add product to database
			if ("burger".equals(category)) {
				dao.addBurgerProduct(newProduct, breadId);
			} else {
				dao.addProduct(category, newProduct);
			}

			// Handle image if selected
			if (currentImageFile != null) {
				dao.saveItemPicToDB(name, category, currentImageFile.getAbsolutePath());
				dao.loadItemPics(category, name);
			}

			// Store the product for potential use in burger ingredients
			lastAddedProduct = newProduct;

			showAlert("Success", "Product added successfully!", Alert.AlertType.INFORMATION);

			// Auto-redirect to burger ingredients if category is burger
			if ("burger".equals(category)) {
				redirectToBurgerIngredients(event);
			} else {
				clearFields(); // Only clear fields if not redirecting
			}

		} catch (Exception e) {
			showAlert("Error", "Failed to add product: " + e.getMessage(), Alert.AlertType.ERROR);
			e.printStackTrace();
		}
	}

	private boolean isAnyFieldEmpty() {
		return nameField.getText().trim().isEmpty()
				|| swNameField.getText().trim().isEmpty()
				|| priceField.getText().trim().isEmpty()
				|| dietField.getText().trim().isEmpty()
				|| stockField.getText().trim().isEmpty()
				|| sizeField.getText().trim().isEmpty()
				|| descField.getText().trim().isEmpty()
				|| swDescField.getText().trim().isEmpty()
				|| categoryField.getValue() == null;
		// Note: breadIdField is not required for all categories, so not included in validation
	}

	private void showAlert(String title, String message, Alert.AlertType alertType) {
		Alert alert = new Alert(alertType);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	@FXML
	private void handleClearFields(ActionEvent event) {
		clearFields();
	}

	private void clearFields() {
		nameField.clear();
		swNameField.clear();
		priceField.clear();
		dietField.clear();
		stockField.clear();
		sizeField.clear();
		descField.clear();
		swDescField.clear();
		breadIdField.clear();
		categoryField.setValue("burger"); // Reset to default category
		// bread_id will be automatically set to 1 by the listener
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
			if (selectedFile.length() > 50_000_000) {
				showAlert("Error", "File too large. Maximum size is 50 MB.",
						Alert.AlertType.ERROR);
				throw new IllegalArgumentException("Error file too large");
			}

			currentImageFile = selectedFile;

			selectedFileLabel.setText("Selected: " + selectedFile.getName());
			System.out.println("Selected file: " + selectedFile.getAbsolutePath());
		}
	}

	private void redirectToBurgerIngredients(ActionEvent event) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddBurgerIngredient.fxml"));
			Parent root = loader.load();

			// Get the controller and pass the burger product
			AddBurgerIngredientController controller = loader.getController();

			// Pass the last added product (the burger) to the ingredient controller
			if (lastAddedProduct != null) {
				controller.setCurrentBurgerProduct(lastAddedProduct);
				controller.setDatabaseManager(dao); // Also pass the database manager
			}

			// Get current stage and set new scene
			Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
			stage.setScene(new Scene(root));
			stage.setTitle("Add Burger Ingredients");
			stage.show();

			System.out.println("Redirected to burger ingredients with product: " +
					(lastAddedProduct != null ? lastAddedProduct.getProductName() : "null"));

		} catch (Exception e) {
			System.err.println("Error redirecting to burger ingredients: " + e.getMessage());
			e.printStackTrace();
			showAlert("Navigation Error", "Could not open burger ingredients page: " + e.getMessage(), Alert.AlertType.ERROR);
		}
	}
	private Product lastAddedProduct;


}