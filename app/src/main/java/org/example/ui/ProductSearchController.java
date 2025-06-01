package org.example.ui;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import org.example.*;

public class ProductSearchController implements Initializable {
	@FXML private TextField searchField;
	@FXML private ComboBox<String> productTypeComboBox;
	@FXML private TableView<ProductItem> productTable;
	@FXML private TableColumn<ProductItem, Integer> idColumn;
	@FXML private TableColumn<ProductItem, String> nameColumn;
	@FXML private TableColumn<ProductItem, String> nameSwedishColumn;
	@FXML private TableColumn<ProductItem, String> descriptionColumn;
	@FXML private TableColumn<ProductItem, String> descriptionSwedishColumn;
	@FXML private TableColumn<ProductItem, Integer> priceColumn;
	@FXML private TableColumn<ProductItem, Integer> stockColumn;
	@FXML private TableColumn<ProductItem, String> dietColumn;
	@FXML private TableColumn<ProductItem, String> imageColumn;
	@FXML private Button editButton;
	@FXML private Button deleteButton;

	private DatabaseManager databaseDAO;
	private ObservableList<ProductItem> allProducts;
	private ObservableList<ProductItem> filteredProducts;
	private String currentTableName;

	// Product data model for table display
	public static class ProductItem {
		private final SimpleIntegerProperty id;
		private final SimpleStringProperty name;
		private final SimpleStringProperty nameSwedish;
		private final SimpleStringProperty description;
		private final SimpleStringProperty descriptionSwedish;
		private final SimpleIntegerProperty price;
		private final SimpleIntegerProperty stock;
		private final SimpleStringProperty dietRestriction;
		private final SimpleStringProperty hasImage;
		private final String tableName;

		public ProductItem(String tableName, int id, String name, String nameSwedish,
			String description, String descriptionSwedish,
			int price, int stock, String dietRestriction, boolean hasImage) {
			this.tableName = tableName;
			this.id = new SimpleIntegerProperty(id);
			this.name = new SimpleStringProperty(name);
			this.nameSwedish = new SimpleStringProperty(nameSwedish);
			this.description = new SimpleStringProperty(description);
			this.descriptionSwedish = new SimpleStringProperty(descriptionSwedish);
			this.price = new SimpleIntegerProperty(price);
			this.stock = new SimpleIntegerProperty(stock);
			this.hasImage = new SimpleStringProperty(hasImage ? "Yes" : "No");
			this.dietRestriction = new SimpleStringProperty(dietRestriction != null ? dietRestriction : "");
		}

		public int getId() { return id.get(); }
		public String getName() { return name.get(); }
		public String getNameSwedish() { return nameSwedish.get(); }
		public String getDescription() { return description.get(); }
		public String getDescriptionSwedish() { return descriptionSwedish.get(); }
		public int getPrice() { return price.get(); }
		public int getStock() { return stock.get(); }
		public String getDietRestriction() { return dietRestriction.get(); }
		public String getTableName() { return tableName; }
		public String getHasImage() { return hasImage.get(); }
	}

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		databaseDAO = new DatabaseManager();

		// Set up table columns
		idColumn.setCellValueFactory(cellData -> cellData.getValue().id.asObject());
		nameColumn.setCellValueFactory(cellData -> cellData.getValue().name);
		nameSwedishColumn.setCellValueFactory(cellData -> cellData.getValue().nameSwedish);
		descriptionColumn.setCellValueFactory(cellData -> cellData.getValue().description);
		descriptionSwedishColumn.setCellValueFactory(cellData -> cellData.getValue().descriptionSwedish);
		priceColumn.setCellValueFactory(cellData -> cellData.getValue().price.asObject());
		stockColumn.setCellValueFactory(cellData -> cellData.getValue().stock.asObject());
		dietColumn.setCellValueFactory(cellData -> cellData.getValue().dietRestriction);
		imageColumn.setCellValueFactory(cellData -> cellData.getValue().hasImage);

		// Set up product type combo box
		ObservableList<String> productTypes = FXCollections.observableArrayList(
			"burger", "bread", "burger_meat", "drink", "fries", "sauce", "vegetable",
			"nugget", "dessert"
		);
		productTypeComboBox.setItems(productTypes);
		productTypeComboBox.getSelectionModel().select(0); // Default to burger
		currentTableName = "burger";

		// Add listener to combo box to reload products when selection changes
		productTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
			(observable, oldValue, newValue) -> {
				if (newValue != null) {
					currentTableName = newValue;
					loadProducts(currentTableName);
				}
			}
		);

		// Initialize products with default selected table
		loadProducts(currentTableName);

		// Disable buttons until selection is made
		editButton.setDisable(true);
		deleteButton.setDisable(true);

		// Add listener for table selection
		productTable.getSelectionModel().selectedItemProperty().addListener(
			(obs, oldSelection, newSelection) -> {
				boolean hasSelection = newSelection != null;
				editButton.setDisable(!hasSelection);
				deleteButton.setDisable(!hasSelection);
			}
		);
	}

	private void loadProducts(String tableName) {
		try {
			List<Map<String, Object>> productsData = databaseDAO.getTableData(tableName);

			// Convert DB results to ProductItems
			List<ProductItem> items = new ArrayList<>();

			for (Map<String, Object> row : productsData) {
				// Get ID field (different for each table type)
				int id = (int) row.get(tableName + "_id");

				// Common fields with table prefix
				String name = (String) row.get(tableName + "_name");
				String nameSwedish = (String) row.get(tableName + "_name_swedish");
				String description = (String) row.get(tableName + "_description");
				String descriptionSwedish = (String) row.get(tableName + "_description_swedish");
				int price = ((Number) row.get(tableName + "_price")).intValue();
				int stock = ((Number) row.get(tableName + "_stock")).intValue();
				String dietRestriction = (String) row.get(tableName + "_diet_restriction");

				// Check if image exists
				boolean hasImage = getClass().getResource("/images/" +
					name.toLowerCase().replace(" ", "-") + ".png") != null;

				items.add(new ProductItem(
					tableName, id, name, nameSwedish, description,
					descriptionSwedish, price, stock, dietRestriction, hasImage
				));
			}

			allProducts = FXCollections.observableArrayList(items);
			filteredProducts = FXCollections.observableArrayList(allProducts);
			productTable.setItems(filteredProducts);

		} catch (SQLException e) {
			showAlert("Database Error", "Error Loading Products",
				"Could not load products from the database: " + e.getMessage(),
				Alert.AlertType.ERROR);
		}
	}

	@FXML
	private void handleSearch() {
		String searchTerm = searchField.getText().trim().toLowerCase();

		if (searchTerm.isEmpty()) {
			filteredProducts.setAll(allProducts);
		} else {
			filteredProducts.setAll(
				allProducts.stream()
					.filter(product ->
						product.getName().toLowerCase().contains(searchTerm) ||
						product.getNameSwedish().toLowerCase().contains(searchTerm))
					.collect(Collectors.toList())
			);
		}

		productTable.setItems(filteredProducts);
	}

	@FXML
	private void handleEdit() {
		ProductItem selectedProduct = productTable.getSelectionModel().getSelectedItem();
		if (selectedProduct == null) {
			showAlert("Selection Error", "No Product Selected",
				"Please select a product to edit.", Alert.AlertType.WARNING);
			return;
		}

		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ProductEdit.fxml"));
			Parent root = loader.load();

			// Get controller and initialize with selected product
			EditProductController controller = loader.getController();
			controller.initData(
				selectedProduct.getTableName(),
				selectedProduct.getId(),
				selectedProduct.getName(),
				selectedProduct.getNameSwedish(),
				selectedProduct.getDescription(),
				selectedProduct.getDescriptionSwedish(),
				selectedProduct.getPrice(),
				selectedProduct.getStock(),
				selectedProduct.getDietRestriction()
			);

			Stage stage = new Stage();
			stage.setTitle("Edit Product");
			stage.setScene(new Scene(root));
			stage.setOnHidden(e -> loadProducts(currentTableName));

			// Get current window to set as owner
			Stage currentStage = (Stage) editButton.getScene().getWindow();
			stage.initOwner(currentStage);
			stage.initModality(Modality.WINDOW_MODAL);

			stage.show();

		} catch (IOException e) {
			showAlert("FXML Error", "Could not open edit form",
				e.getMessage(), Alert.AlertType.ERROR);
		}
	}

	@FXML
	private void handleDelete() {
		ProductItem selectedProduct = productTable.getSelectionModel().getSelectedItem();
		if (selectedProduct == null) {
			showAlert("Selection Error", "No Product Selected",
				"Please select a product to delete.", Alert.AlertType.WARNING);
			return;
		}

		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DeleteConfirmation.fxml"));
			Parent root = loader.load();

			// Get controller and initialize with selected product
			DeleteConfirmationController controller = loader.getController();
			controller.initData(
				selectedProduct.getTableName(),
				selectedProduct.getId(),
				selectedProduct.getName()
			);

			controller.setParentController(this);

			Stage stage = new Stage();
			stage.setTitle("Confirm Delete");
			stage.setScene(new Scene(root));
			stage.setOnHidden(e -> loadProducts(currentTableName));

			// Get current window to set as owner
			Stage currentStage = (Stage) deleteButton.getScene().getWindow();
			stage.initOwner(currentStage);
			stage.initModality(Modality.WINDOW_MODAL);

			stage.show();

		} catch (IOException e) {
			showAlert("FXML Error", "Could not open delete confirmation",
				e.getMessage(), Alert.AlertType.ERROR);
		}
	}


	// Add this method to your existing ProductSearchController class:

	@FXML
	private void handleAdd() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddProduct.fxml"));
			Parent root = loader.load();

			Stage addStage = new Stage();
			addStage.setTitle("Add Product");
			addStage.setScene(new Scene(root));
			addStage.initModality(Modality.APPLICATION_MODAL);
			addStage.initOwner(productTable.getScene().getWindow());
			addStage.setOnHidden(e -> refreshTable()); // Refresh after add
			addStage.show();

		} catch (IOException e) {
			showAlert("FXML Error", "Could not open add product view",
					"Error: " + e.getMessage(), Alert.AlertType.ERROR);
		}
	}

	@FXML
	private void handleCancel(ActionEvent event) {
		Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
		stage.close();
	}

	public void refreshTable() {
		loadProducts(currentTableName);
	}

	private void showAlert(String title, String header, String content, Alert.AlertType type) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		alert.showAndWait();
	}
}

