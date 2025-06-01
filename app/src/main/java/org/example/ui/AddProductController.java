package org.example.ui;

import java.io.*;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
	@FXML private ImageView imageView;

	private File currentImageFile;
	private byte[] imageBytes;
	private final DatabaseManager dao = new DatabaseManager();
	private Product lastAddedProduct;

	// Flag to determine size field type based on category
	private boolean useKidsSize = false;

	private final ObservableList<String> categories = FXCollections.observableArrayList(
			"bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
			"drink", "fries", "meal", "meal_burger", "meal_drink", "meal_fries",
			"meal_nugget", "meal_sauce", "meat", "nugget", "sauce", "vegetable"
	);

	private final String[] dietOptions = {"None", "Vegetarian", "Vegan", "Gluten-Free", "Lactose-Free", "Halal", "Kosher", "Sugar Free"};
	private final String[] sizeOptions = {"S", "M", "Std", "L", "XL"};
	private final String[] kidsSizeOptions = {"Small", "Regular", "Large"};
	private final String[] numericSizeOptions = {"1", "2", "3", "4", "5"};

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		categoryField.setItems(categories);
		categoryField.setValue("burger");

		dietField.setPromptText("e.g., Vegetarian, Vegan, Gluten-Free");

		// Set up category listener to determine size field type
		categoryField.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
			updateSizeFieldForCategory(newValue);

			if ("burger".equals(newValue)) {
				breadIdField.setText("1");
			} else {
				breadIdField.clear();
			}
		});

		breadIdField.setText("1");
		updateSizeFieldForCategory("burger"); // Initialize size field
	}

	private void updateSizeFieldForCategory(String category) {
		// Define which categories use kids_size (string) vs size (tinyint)
		// Adjust these categories based on your actual database schema
		if (category != null && (category.equals("meal") || category.equals("meat") ||
				category.equals("bread") || category.equals("burger") || category.equals("dessert"))) {
			useKidsSize = true;
			sizeField.setPromptText("Enter kids size (1 for yes ,0 for no)");
		} else {
			useKidsSize = false;
			sizeField.setPromptText("Enter size (S, M, Std, L, XL, etc.)");
		}

		// Clear the field when switching categories
		sizeField.clear();
	}

	@FXML
	private void handleAddProduct(ActionEvent event) {
		try {
			if (isAnyFieldEmpty()) {
				showAlert("Input Error", "All fields are required.", Alert.AlertType.ERROR);
				return;
			}

			String name = nameField.getText().trim();
			String swName = swNameField.getText().trim();
			String category = categoryField.getValue();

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

			// Validate size based on field type
			if (!validateSizeField(size)) {
				return;
			}

			Product newProduct = new Product(0, name, swName, price, diet, stock, desc, size, swDesc);

			if ("burger".equals(category)) {
				dao.addBurgerProduct(newProduct, breadId);
			} else {
				dao.addProduct(category, newProduct);
			}

			if (currentImageFile != null) {
				dao.saveItemPicToDB(name, category, currentImageFile.getAbsolutePath());
			}

			lastAddedProduct = newProduct;
			showAlert("Success", "Product added successfully!", Alert.AlertType.INFORMATION);

			if ("burger".equals(category)) {
				redirectToBurgerIngredients(event);
			} else {
				clearFields();
			}

		} catch (Exception e) {
			showAlert("Error", "Failed to add product: " + e.getMessage(), Alert.AlertType.ERROR);
			e.printStackTrace();
		}
	}

	private boolean validateSizeField(String size) {
		if (useKidsSize) {
			// For kids size tables, accept any string
			if (size.isEmpty()) {
				showAlert("Input Error", "Size is required.", Alert.AlertType.ERROR);
				return false;
			}
			return true;
		} else {
			// For numeric size tables, validate numeric input
			try {
				int sizeInt = Integer.parseInt(size);
				if (sizeInt < 1 || sizeInt > 5) {
					showAlert("Input Error", "Numeric size must be between 1 and 5.", Alert.AlertType.ERROR);
					return false;
				}
				return true;
			} catch (NumberFormatException e) {
				// If not numeric, check if it's a valid string size
				String[] validStringSizes = {"S", "M", "Std", "L", "XL", "Small", "Medium", "Standard", "Large", "Extra Large"};
				for (String validSize : validStringSizes) {
					if (validSize.equalsIgnoreCase(size)) {
						return true;
					}
				}
				showAlert("Input Error", "Invalid size. Use 1-5 or S, M, Std, L, XL.", Alert.AlertType.ERROR);
				return false;
			}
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
				showAlert("Error", "File too large. Maximum size is 50 MB.", Alert.AlertType.ERROR);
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

				Image image = new Image(new FileInputStream(selectedFile));
				imageView.setImage(image);
				selectedFileLabel.setText("Selected: " + selectedFile.getName());

			} catch (IOException e) {
				showAlert("Image Error", "Could not load image: " + e.getMessage(), Alert.AlertType.ERROR);
			}
		}
	}

	private void redirectToBurgerIngredients(ActionEvent event) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddBurgerIngredient.fxml"));
			Parent root = loader.load();

			AddBurgerIngredientController controller = loader.getController();

			if (lastAddedProduct != null) {
				controller.setCurrentBurgerProduct(lastAddedProduct);
				controller.setDatabaseManager(dao);
			}

			Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
			stage.setScene(new Scene(root));
			stage.setTitle("Add Burger Ingredients");
			stage.show();

		} catch (Exception e) {
			showAlert("Navigation Error", "Could not open burger ingredients page: " + e.getMessage(), Alert.AlertType.ERROR);
			e.printStackTrace();
		}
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
		categoryField.setValue("burger");
		selectedFileLabel.setText("No file selected");
		imageView.setImage(null);
		currentImageFile = null;
		imageBytes = null;

		// Reset size field for burger category
		updateSizeFieldForCategory("burger");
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

		// Choose appropriate size options based on current category
		String[] currentSizeOptions = useKidsSize ? kidsSizeOptions :
				(useKidsSize ? sizeOptions : numericSizeOptions);

		for (String option : currentSizeOptions) {
			Button btn = new Button(option);
			btn.setPrefWidth(200);
			btn.setOnAction(e -> {
				sizeField.setText(option);
				sizeOptionsStage.close();
			});
			vbox.getChildren().add(btn);
		}

		// Add string size options for non-kids categories too
		if (!useKidsSize) {
			for (String option : sizeOptions) {
				Button btn = new Button(option);
				btn.setPrefWidth(200);
				btn.setOnAction(e -> {
					sizeField.setText(option);
					sizeOptionsStage.close();
				});
				vbox.getChildren().add(btn);
			}
		}

		Scene scene = new Scene(vbox);
		sizeOptionsStage.setScene(scene);
		sizeOptionsStage.initModality(Modality.WINDOW_MODAL);
		sizeOptionsStage.initOwner(((Node)event.getSource()).getScene().getWindow());
		sizeOptionsStage.showAndWait();
	}
}