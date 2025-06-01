package org.example.ui;

import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javafx.beans.property.*;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.stage.*;

import org.example.*;
import org.example.ui.*;
import static org.example.Babel.$;
import static org.example.Babel.C$;

public class EditMealController {
	@FXML private Tab burgerTab, dessertTab, drinkTab, friesTab, nuggetTab,
		sauceTab;
	@FXML private Label availableProductsLabel, availableProductsLabel1,
		availableProductsLabel2, availableProductsLabel3,
		availableProductsLabel4, availableProductsLabel5, editMealLabel,
		mealDescLabel, mealDescSwedishLabel, mealDietLabel, mealIdLabel,
		mealImageLabel, mealKidsSizeLabel, mealNameLabel, mealNameSwedishLabel,
		mealPriceLabel, mealStockLabel, productsInMealLabel,
		productsInMealLabel1, productsInMealLabel2, productsInMealLabel3,
		productsInMealLabel4, productsInMealLabel5;
	@FXML private Button cancelBtn, updateMealBtn;

	@FXML private TitledPane mealInfoPane, mealProductPane;

	@FXML private CheckBox kidsSizeCheckBox;
	@FXML private TextArea descField, descSwedishField;
	@FXML private TextField dietField, idField, nameField, nameSwedishField,
		priceField, stockField;

	// Image controls
	@FXML private ImageView imageView;
	@FXML private Button chooseImageBtn;

	// Product Tables - Products in meal
	@FXML private TableView<MealProduct> burgerTable, dessertTable, drinkTable,
		friesTable, nuggetTable, sauceTable;

	// Available Product Tables
	@FXML private TableView<AvailableProduct> availableBurgerTable,
		availableDessertTable, availableDrinkTable, availableFriesTable,
		availableNuggetTable, availableSauceTable;

	// Buttons for each product type
	@FXML private Button addBurgerBtn,  updateBurgerBtn,  removeBurgerBtn;
	@FXML private Button addDrinkBtn,   updateDrinkBtn,   removeDrinkBtn;
	@FXML private Button addFriesBtn,   updateFriesBtn,   removeFriesBtn;
	@FXML private Button addSauceBtn,   updateSauceBtn,   removeSauceBtn;
	@FXML private Button addNuggetBtn,  updateNuggetBtn,  removeNuggetBtn;
	@FXML private Button addDessertBtn, updateDessertBtn, removeDessertBtn;

	private DatabaseManager databaseDAO;
	private RefreshableController parentController;
	private AdminMenuController.MealData mealData;

	// Image management - to hold the raw bytes of the selected image
	private byte[] imageBytes;
	private boolean imageChanged = false;

	// Observable lists for each product type
	private ObservableList<MealProduct> burgerProducts
		= FXCollections.observableArrayList();
	private ObservableList<MealProduct> drinkProducts
		= FXCollections.observableArrayList();
	private ObservableList<MealProduct> friesProducts
		= FXCollections.observableArrayList();
	private ObservableList<MealProduct> sauceProducts
		= FXCollections.observableArrayList();
	private ObservableList<MealProduct> nuggetProducts
		= FXCollections.observableArrayList();
	private ObservableList<MealProduct> dessertProducts
		= FXCollections.observableArrayList();

	private ObservableList<AvailableProduct> availableBurgers
		= FXCollections.observableArrayList();
	private ObservableList<AvailableProduct> availableDrinks
		= FXCollections.observableArrayList();
	private ObservableList<AvailableProduct> availableFries
		= FXCollections.observableArrayList();
	private ObservableList<AvailableProduct> availableSauces
		= FXCollections.observableArrayList();
	private ObservableList<AvailableProduct> availableNuggets
		= FXCollections.observableArrayList();
	private ObservableList<AvailableProduct> availableDesserts
		= FXCollections.observableArrayList();

	public void initialize() {
		databaseDAO = new DatabaseManager();
		setupTranslations();
		setupProductTables();
		setupButtonStates();
	}

	private void setupTranslations() {
		addBurgerBtn.setText($("← Add"));
		addDessertBtn.setText($("← Add"));
		addDrinkBtn.setText($("← Add"));
		addFriesBtn.setText($("← Add"));
		addNuggetBtn.setText($("← Add"));
		addSauceBtn.setText($("← Add"));
		availableProductsLabel.setText($("Available Products:"));
		availableProductsLabel1.setText($("Available Products:"));
		availableProductsLabel2.setText($("Available Products:"));
		availableProductsLabel3.setText($("Available Products:"));
		availableProductsLabel4.setText($("Available Products:"));
		availableProductsLabel5.setText($("Available Products:"));
		burgerTab.setText($("Burgers"));
		cancelBtn.setText($("Cancel"));
		chooseImageBtn.setText($("Choose Image"));
		dessertTab.setText($("Desserts"));
		drinkTab.setText("Drinks");
		editMealLabel.setText($("Edit Meal"));
		friesTab.setText($("Fries"));
		mealDescLabel.setText($("Description") + ":");
		mealDescSwedishLabel.setText($("Description (Swedish)") + ":");
		mealDietLabel.setText($("Diet Restriction") + ":");
		mealIdLabel.setText($("ID") + ":");
		mealImageLabel.setText($("Image"));
		mealInfoPane.setText($("Basic Meal Information"));
		mealKidsSizeLabel.setText($("Kids Size Meal") + ":");
		mealNameLabel.setText(C$("Language Tag", "Name") + ":");
		mealNameSwedishLabel.setText($("Name (Swedish)") + ":");
		mealPriceLabel.setText($("Price") + ":");
		mealProductPane.setText($("Meal Products"));
		mealStockLabel.setText($("Stock") + ":");
		nuggetTab.setText($("Nuggets"));
		productsInMealLabel.setText($("Products in Meal:"));
		productsInMealLabel1.setText($("Products in Meal:"));
		productsInMealLabel2.setText($("Products in Meal:"));
		productsInMealLabel3.setText($("Products in Meal:"));
		productsInMealLabel4.setText($("Products in Meal:"));
		productsInMealLabel5.setText($("Products in Meal:"));
		removeBurgerBtn.setText($("Remove"));
		removeDessertBtn.setText($("Remove"));
		removeDrinkBtn.setText($("Remove"));
		removeFriesBtn.setText($("Remove"));
		removeNuggetBtn.setText($("Remove"));
		removeSauceBtn.setText($("Remove"));
		sauceTab.setText($("Sauces"));
		updateBurgerBtn.setText($("Update Count"));
		updateDessertBtn.setText($("Update Count"));
		updateDrinkBtn.setText($("Update Count"));
		updateFriesBtn.setText($("Update Count"));
		updateMealBtn.setText($("Update Meal"));
		updateNuggetBtn.setText($("Update Count"));
		updateSauceBtn.setText($("Update Count"));
	}

	// Image event handler - similar to your AddMealController
	@FXML
	public void handleChooseImage(ActionEvent event) {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Select Meal Image");
		fileChooser.getExtensionFilters().addAll(
			new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
		);
		File selectedFile = fileChooser.showOpenDialog(imageView.getScene().getWindow());

		if (selectedFile != null) {
			try (FileInputStream fis = new FileInputStream(selectedFile);
				 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

				byte[] buf = new byte[1024];
				int bytesRead;
				while ((bytesRead = fis.read(buf)) != -1)
					bos.write(buf, 0, bytesRead);

				imageBytes = bos.toByteArray();
				imageView.setImage(new Image(new FileInputStream(selectedFile)));
				imageChanged = true;
			} catch (IOException e) {
				showError($("Image Error"),
					$("Could not load image: %s", e.getMessage()));
			}
		}
	}

	public void setMealData(AdminMenuController.MealData mealData) {
		this.mealData = mealData;

		populateFields();
		loadMealImage(); // Load existing image
		loadMealProducts();
		loadAvailableProducts();
	}

	private void loadMealImage() {
		try {
			// Get existing image from mealData
			byte[] existingImageBytes = mealData.getImage();

			if (existingImageBytes != null && existingImageBytes.length > 0) {
				// Create Image from byte array
				ByteArrayInputStream bis = new ByteArrayInputStream(existingImageBytes);
				Image image = new Image(bis);

				// Check if image loaded successfully
				if (!image.isError()) {
					imageView.setImage(image);
					imageBytes = existingImageBytes; // Keep the original bytes
					imageChanged = false; // Mark as not changed since we're loading existing
				} else {
					System.err.printf(
						"Error creating JavaFX Image from byte array: %s\n",
						image.getException());
				}
			} else
				imageView.setImage(null);
		} catch (Exception e) {
			System.err.println("Failed to load existing image: " + e.getMessage());
			e.printStackTrace();
		}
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
		if (!validateFields())
			return;

		try {
			// Update meal with image if it was changed
			byte[] imageToSave = imageChanged ? imageBytes : null;

			databaseDAO.updateMeal(
				mealData.getActualMealId(),
				nameField.getText().trim(),
				nameSwedishField.getText().trim(),
				descField.getText().trim(),
				descSwedishField.getText().trim(),
				Integer.parseInt(priceField.getText().trim()),
				Integer.parseInt(stockField.getText().trim()),
				dietField.getText().trim(),
				imageToSave, // Pass the image bytes if changed
				kidsSizeCheckBox.isSelected()
			);

			showInfo($("Success"), $("Meal updated successfully."));
			if (parentController != null)
				parentController.refreshTable();
			onCancelClicked();
		} catch (SQLException e) {
			showError($("Update Error"),
				$("Failed to update meal: %s", e.getMessage()));
		} catch (NumberFormatException e) {
			showError($("Invalid Input"),
				$("Please check price- and stock values."));
		}
	}

	private boolean validateFields() {
		if (nameField.getText().trim().isEmpty()) {
			showError($("Input Error"), $("The meal’s name is required."));
			return false;
		}

		try {
			int price = Integer.parseInt(priceField.getText().trim());
			if (price < 0) {
				showError($("Input Error"), $("The price must be positive."));
				return false;
			}
		} catch (NumberFormatException e) {
			showError($("Input Error"), $("Please enter a valid price."));
			return false;
		}

		try {
			int stock = Integer.parseInt(stockField.getText().trim());
			if (stock < 0) {
				showError($("Input Error"), $("The stock must be positive."));
				return false;
			}
		} catch (NumberFormatException e) {
			showError($("Input Error"), $("Please enter a valid stock number."));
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

	// Keep all your existing product management methods...
	private void setupProductTables() {
		// Setup meal product tables (products already in the meal)
		setupMealProductTable(burgerTable);
		setupMealProductTable(drinkTable);
		setupMealProductTable(friesTable);
		setupMealProductTable(sauceTable);
		setupMealProductTable(nuggetTable);
		setupMealProductTable(dessertTable);

		// Setup available product tables
		setupAvailableProductTable(availableBurgerTable);
		setupAvailableProductTable(availableDrinkTable);
		setupAvailableProductTable(availableFriesTable);
		setupAvailableProductTable(availableSauceTable);
		setupAvailableProductTable(availableNuggetTable);
		setupAvailableProductTable(availableDessertTable);

		// Set data to tables
		burgerTable.setItems(burgerProducts);
		drinkTable.setItems(drinkProducts);
		friesTable.setItems(friesProducts);
		sauceTable.setItems(sauceProducts);
		nuggetTable.setItems(nuggetProducts);
		dessertTable.setItems(dessertProducts);

		availableBurgerTable.setItems(availableBurgers);
		availableDrinkTable.setItems(availableDrinks);
		availableFriesTable.setItems(availableFries);
		availableSauceTable.setItems(availableSauces);
		availableNuggetTable.setItems(availableNuggets);
		availableDessertTable.setItems(availableDesserts);
	}

	private void setupButtonStates() {
		// Add selection listeners to enable/disable buttons based on table selections
		setupButtonStateForProductType(
			burgerTable, availableBurgerTable, updateBurgerBtn,
			removeBurgerBtn, addBurgerBtn);
		setupButtonStateForProductType(
			drinkTable, availableDrinkTable, updateDrinkBtn,
			removeDrinkBtn, addDrinkBtn);
		setupButtonStateForProductType(
			friesTable, availableFriesTable, updateFriesBtn,
			removeFriesBtn, addFriesBtn);
		setupButtonStateForProductType(
			sauceTable, availableSauceTable, updateSauceBtn,
			removeSauceBtn, addSauceBtn);
		setupButtonStateForProductType(
			nuggetTable, availableNuggetTable, updateNuggetBtn,
			removeNuggetBtn, addNuggetBtn);
		setupButtonStateForProductType(
			dessertTable, availableDessertTable, updateDessertBtn,
			removeDessertBtn, addDessertBtn);
	}

	private void setupButtonStateForProductType(
		TableView<MealProduct> mealTable,
		TableView<AvailableProduct> availableTable,
		Button updateBtn, Button removeBtn, Button addBtn
	) {
		// Initially disable update and remove buttons
		updateBtn.setDisable(true);
		removeBtn.setDisable(true);
		addBtn.setDisable(true);

		// Enable/disable based on meal table selection
		mealTable.getSelectionModel().selectedItemProperty().addListener(
			(obs, oldSelection, newSelection) -> {
				boolean hasSelection = newSelection != null;
				updateBtn.setDisable(!hasSelection);
				removeBtn.setDisable(!hasSelection);
			});

		// Enable/disable add button based on available table selection
		availableTable.getSelectionModel().selectedItemProperty().addListener(
			(obs, oldSelection, newSelection) -> {
				addBtn.setDisable(newSelection == null);
			});
	}

	private void setupMealProductTable(TableView<MealProduct> table) {
		TableColumn<MealProduct, String> nameCol
			= new TableColumn<>($("Name"));
		nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
		nameCol.setPrefWidth(150);

		TableColumn<MealProduct, Integer> countCol
			= new TableColumn<>($("Count"));
		countCol.setCellValueFactory(new PropertyValueFactory<>("count"));
		countCol.setPrefWidth(80);

		TableColumn<MealProduct, Integer> priceCol
			= new TableColumn<>($("Price"));
		priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
		priceCol.setPrefWidth(80);

		table.getColumns().clear();
		table.getColumns().addAll(nameCol, countCol, priceCol);
	}

	private void setupAvailableProductTable(TableView<AvailableProduct> table) {
		TableColumn<AvailableProduct, String> nameCol
			= new TableColumn<>($("Name"));
		nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
		nameCol.setPrefWidth(150);

		TableColumn<AvailableProduct, Integer> stockCol
			= new TableColumn<>($("Stock"));
		stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
		stockCol.setPrefWidth(80);

		TableColumn<AvailableProduct, Integer> priceCol
			= new TableColumn<>($("Price"));
		priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
		priceCol.setPrefWidth(80);

		table.getColumns().clear();
		table.getColumns().addAll(nameCol, stockCol, priceCol);
	}

	// Button Action Methods for each product type
	@FXML private void onAddBurger() { handleAddProduct("burger", availableBurgerTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onUpdateBurgerCount() { handleUpdateProductCount("burger", burgerTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onRemoveBurger() { handleRemoveProduct("burger", burgerTable.getSelectionModel().getSelectedItem()); }

	@FXML private void onAddDrink() { handleAddProduct("drink", availableDrinkTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onUpdateDrinkCount() { handleUpdateProductCount("drink", drinkTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onRemoveDrink() { handleRemoveProduct("drink", drinkTable.getSelectionModel().getSelectedItem()); }

	@FXML private void onAddFries() { handleAddProduct("fries", availableFriesTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onUpdateFriesCount() { handleUpdateProductCount("fries", friesTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onRemoveFries() { handleRemoveProduct("fries", friesTable.getSelectionModel().getSelectedItem()); }

	@FXML private void onAddSauce() { handleAddProduct("sauce", availableSauceTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onUpdateSauceCount() { handleUpdateProductCount("sauce", sauceTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onRemoveSauce() { handleRemoveProduct("sauce", sauceTable.getSelectionModel().getSelectedItem()); }

	@FXML private void onAddNugget() { handleAddProduct("nugget", availableNuggetTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onUpdateNuggetCount() { handleUpdateProductCount("nugget", nuggetTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onRemoveNugget() { handleRemoveProduct("nugget", nuggetTable.getSelectionModel().getSelectedItem()); }

	@FXML private void onAddDessert() { handleAddProduct("dessert", availableDessertTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onUpdateDessertCount() { handleUpdateProductCount("dessert", dessertTable.getSelectionModel().getSelectedItem()); }
	@FXML private void onRemoveDessert() { handleRemoveProduct("dessert", dessertTable.getSelectionModel().getSelectedItem()); }

	// Generic handler methods
	private void handleAddProduct(String productType, AvailableProduct product) {
		if (product == null) {
			showError("Selection Error", "Please select a product to add.");
			return;
		}

		TextInputDialog dialog = new TextInputDialog("1");
		dialog.setTitle("Add Product to Meal");
		dialog.setHeaderText("Add " + product.getName() + " to meal");
		dialog.setContentText("Enter quantity:");

		dialog.showAndWait().ifPresent(result -> {
			try {
				int quantity = Integer.parseInt(result);
				if (quantity > 0) {
					// Add the product to the meal using your current database structure
					addProductToMeal(productType, mealData.getActualMealId(), product.getId(), quantity);
					showInfo("Success", "Product added to meal successfully!");
					loadMealProducts(); // Refresh the meal products display
				} else {
					showError("Invalid Input", "Quantity must be greater than 0.");
				}
			} catch (NumberFormatException e) {
				showError("Invalid Input", "Please enter a valid number.");
			}
		});
	}

	private void handleUpdateProductCount(String productType, MealProduct mealProduct) {
		if (mealProduct == null) {
			showError("Selection Error", "Please select a product to update.");
			return;
		}

		TextInputDialog dialog = new TextInputDialog(String.valueOf(mealProduct.getCount()));
		dialog.setTitle("Update Product Count");
		dialog.setHeaderText("Update count for " + mealProduct.getName());
		dialog.setContentText("Enter new quantity:");

		dialog.showAndWait().ifPresent(result -> {
			try {
				int newQuantity = Integer.parseInt(result);
				if (newQuantity >= 0) {
					if (newQuantity == 0) {
						// Remove the product if quantity is 0
						handleRemoveProduct(productType, mealProduct);
					} else {
						// Update the product count
						updateProductInMeal(productType, mealData.getActualMealId(), mealProduct.getId(), newQuantity);
						showInfo("Success", "Product count updated successfully!");
						loadMealProducts(); // Refresh the meal products display
					}
				} else {
					showError("Invalid Input", "Quantity cannot be negative.");
				}
			} catch (NumberFormatException e) {
				showError("Invalid Input", "Please enter a valid number.");
			}
		});
	}

	private void handleRemoveProduct(String productType, MealProduct mealProduct) {
		if (mealProduct == null) {
			showError("Selection Error", "Please select a product to remove.");
			return;
		}

		Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
		confirmDialog.setTitle("Remove Product");
		confirmDialog.setHeaderText("Remove " + mealProduct.getName() + " from meal?");
		confirmDialog.setContentText("This action cannot be undone.");

		confirmDialog.showAndWait().ifPresent(response -> {
			if (response == ButtonType.OK) {
				try {
					removeProductFromMeal(productType, mealData.getActualMealId(), mealProduct.getId());
					showInfo("Success", "Product removed from meal successfully!");
					loadMealProducts(); // Refresh the meal products display
				} catch (Exception e) {
					showError("Error", "Failed to remove product from meal: " + e.getMessage());
				}
			}
		});
	}

	// Database operations for meal products
	private void addProductToMeal(String productType, int mealId, int productId, int quantity) {
		try {
			String tableName = "meal_" + productType;
			String sql = String.format(
					"INSERT INTO %s (meal_id, %s_id, meal_%s_count) VALUES (?, ?, ?) " +
							"ON DUPLICATE KEY UPDATE meal_%s_count = meal_%s_count + ?",
					tableName, productType, productType, productType, productType
			);

			try (var conn = databaseDAO.getConnection();
				 var ps = conn.prepareStatement(sql)) {
				ps.setInt(1, mealId);
				ps.setInt(2, productId);
				ps.setInt(3, quantity);
				ps.setInt(4, quantity);
				ps.executeUpdate();
			}
		} catch (SQLException e) {
			showError("Database Error", "Failed to add product to meal: " + e.getMessage());
		}
	}

	private void updateProductInMeal(String productType, int mealId, int productId, int newQuantity) {
		try {
			String tableName = "meal_" + productType;
			String sql = String.format(
					"UPDATE %s SET meal_%s_count = ? WHERE meal_id = ? AND %s_id = ?",
					tableName, productType, productType
			);

			try (var conn = databaseDAO.getConnection();
				 var ps = conn.prepareStatement(sql)) {
				ps.setInt(1, newQuantity);
				ps.setInt(2, mealId);
				ps.setInt(3, productId);
				ps.executeUpdate();
			}
		} catch (SQLException e) {
			showError("Database Error", "Failed to update product count: " + e.getMessage());
		}
	}

	private void removeProductFromMeal(String productType, int mealId, int productId) {
		try {
			String tableName = "meal_" + productType;
			String sql = String.format(
					"DELETE FROM %s WHERE meal_id = ? AND %s_id = ?",
					tableName, productType
			);

			try (var conn = databaseDAO.getConnection();
				 var ps = conn.prepareStatement(sql)) {
				ps.setInt(1, mealId);
				ps.setInt(2, productId);
				ps.executeUpdate();
			}
		} catch (SQLException e) {
			showError("Database Error", "Failed to remove product from meal: " + e.getMessage());
		}
	}

	private void loadMealProducts() {
		try {
			int mealId = mealData.getActualMealId();

			loadMealProductsOfType("burger", mealId, burgerProducts);
			loadMealProductsOfType("drink", mealId, drinkProducts);
			loadMealProductsOfType("fries", mealId, friesProducts);
			loadMealProductsOfType("sauce", mealId, sauceProducts);
			loadMealProductsOfType("nugget", mealId, nuggetProducts);
			loadMealProductsOfType("dessert", mealId, dessertProducts);

		} catch (Exception e) {
			showError("Load Error", "Failed to load meal products: " + e.getMessage());
		}
	}

	private void loadMealProductsOfType(String productType, int mealId, ObservableList<MealProduct> productList) {
		try {
			// Check if the meal_[productType] table exists
			if (!databaseDAO.tableExists("meal_" + productType)) {
				productList.clear();
				return;
			}

			String tableName = "meal_" + productType;
			List<Map<String, Object>> mealProducts = databaseDAO.getTableData(tableName);

			productList.clear();
			for (Map<String, Object> row : mealProducts) {
				int rowMealId = convertToInt(row.get("meal_id"));
				if (rowMealId == mealId) {
					int productId = convertToInt(row.get(productType + "_id"));
					int count = convertToInt(row.get("meal_" + productType + "_count"));

					// Get product details
					List<Map<String, Object>> productDetails = databaseDAO.getTableData(productType);
					for (Map<String, Object> product : productDetails) {
						int prodId = convertToInt(product.get(productType + "_id"));
						if (prodId == productId) {
							String name = (String) product.get(productType + "_name");
							double price = convertToDouble(product.get(productType + "_price"));

							MealProduct mealProduct = new MealProduct(productId, name, count, price);
							productList.add(mealProduct);
							break;
						}
					}
				}
			}
		} catch (SQLException e) {
			System.err.println("Error loading meal products of type " + productType + ": " + e.getMessage());
		}
	}

	private void loadAvailableProducts() {
		try {
			loadAvailableProductsOfType("burger", availableBurgers);
			loadAvailableProductsOfType("drink", availableDrinks);
			loadAvailableProductsOfType("fries", availableFries);
			loadAvailableProductsOfType("sauce", availableSauces);
			loadAvailableProductsOfType("nugget", availableNuggets);
			loadAvailableProductsOfType("dessert", availableDesserts);
		} catch (Exception e) {
			showError("Load Error", "Failed to load available products: " + e.getMessage());
		}
	}

	private void loadAvailableProductsOfType(String productType, ObservableList<AvailableProduct> productList) {
		try {
			List<Map<String, Object>> products = databaseDAO.getTableData(productType);

			productList.clear();
			for (Map<String, Object> row : products) {
				int id = convertToInt(row.get(productType + "_id"));
				String name = (String) row.get(productType + "_name");
				int stock = convertToInt(row.get(productType + "_stock"));
				double price = convertToDouble(row.get(productType + "_price"));

				if (id > 0 && name != null && !name.trim().isEmpty()) {
					AvailableProduct product = new AvailableProduct(id, name, price, stock);
					productList.add(product);
				}
			}
		} catch (SQLException e) {
			System.err.println("Error loading available products of type " + productType + ": " + e.getMessage());
		}
	}

	// Utility methods for type conversion
	private int convertToInt(Object value) {
		if (value == null) return 0;
		if (value instanceof Integer) return (Integer) value;
		if (value instanceof Long) return ((Long) value).intValue();
		if (value instanceof Number) return ((Number) value).intValue();
		try {
			return Integer.parseInt(value.toString());
		} catch (NumberFormatException e) {
			System.err.println("Could not convert value to int: " + value);
			return 0;
		}
	}

	private double convertToDouble(Object value) {
		if (value == null) return 0.0;
		if (value instanceof Double) return (Double) value;
		if (value instanceof Float) return ((Float) value).doubleValue();
		if (value instanceof Integer) return ((Integer) value).doubleValue();
		if (value instanceof Number) return ((Number) value).doubleValue();
		try {
			return Double.parseDouble(value.toString());
		} catch (NumberFormatException e) {
			System.err.println("Could not convert value to double: " + value);
			return 0.0;
		}
	}

	// Inner classes for table data
	public static class MealProduct {
		private final SimpleIntegerProperty id;
		private final SimpleStringProperty name;
		private final SimpleIntegerProperty count;
		private final SimpleDoubleProperty price;

		public MealProduct(int id, String name, int count, double price) {
			this.id = new SimpleIntegerProperty(id);
			this.name = new SimpleStringProperty(name);
			this.count = new SimpleIntegerProperty(count);
			this.price = new SimpleDoubleProperty(price);
		}

		public int getId() { return id.get(); }
		public String getName() { return name.get(); }
		public int getCount() { return count.get(); }
		public double getPrice() { return price.get(); }
		public void setCount(int count) { this.count.set(count); }
	}

	public static class AvailableProduct {
		private final SimpleIntegerProperty id;
		private final SimpleStringProperty name;
		private final SimpleDoubleProperty price;
		private final SimpleIntegerProperty stock;

		public AvailableProduct(int id, String name, double price, int stock) {
			this.id = new SimpleIntegerProperty(id);
			this.name = new SimpleStringProperty(name);
			this.price = new SimpleDoubleProperty(price);
			this.stock = new SimpleIntegerProperty(stock);
		}

		public int getId() { return id.get(); }
		public String getName() { return name.get(); }
		public double getPrice() { return price.get(); }
		public int getStock() { return stock.get(); }
	}
}