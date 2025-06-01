package org.example.ui;
import org.example.ui.MealAddProductController.ProductItem;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import org.example.*;

public class AddBurgerIngredientController implements Initializable {

    @FXML
    private TextField productId1;
    @FXML
    private TextField productId2;
    @FXML
    private TextField productId3;

    @FXML
    private TextField count1;
    @FXML
    private TextField count2;
    @FXML
    private TextField count3;

    @FXML
    private ChoiceBox<String> ingredientTable1;
    @FXML
    private ChoiceBox<String> ingredientTable2;
    @FXML
    private ChoiceBox<String> ingredientTable3;

    @FXML
    private ComboBox<String> productTypeComboBox;
    @FXML
    private TextField searchField;
    @FXML
    private TableView<ProductItem> productTable;
    @FXML
    private TableColumn<ProductItem, Integer> idColumn;
    @FXML
    private TableColumn<ProductItem, String> nameColumn;
    @FXML
    private TableColumn<ProductItem, String> nameSwedishColumn;
    @FXML
    private TableColumn<ProductItem, String> descriptionColumn;
    @FXML
    private TableColumn<ProductItem, String> descriptionSwedishColumn;
    @FXML
    private TableColumn<ProductItem, Integer> priceColumn;
    @FXML
    private TableColumn<ProductItem, Integer> stockColumn;
    @FXML
    private TableColumn<ProductItem, String> dietColumn;

    // Add a label to display current burger info
    @FXML
    private Label currentBurgerLabel;

    // Add Cancel button reference
    @FXML
    private Button cancelButton;

    private int burgerID;
    private Product currentBurgerProduct; // Store the full burger product
    private DatabaseManager databaseDAO;
    private ObservableList<ProductItem> allProducts;
    private ObservableList<ProductItem> filteredProducts;
    private String currentTableName;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize database manager
        databaseDAO = new DatabaseManager();

        // Set up table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("nameSwedish"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("descriptionSwedish"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        dietColumn.setCellValueFactory(new PropertyValueFactory<>("dietRestriction"));

        // Set up product types
        ObservableList<String> productTypes = FXCollections.observableArrayList(
                "vegetable", "sauce", "meat"
        );
        productTypeComboBox.setItems(productTypes);
        productTypeComboBox.getSelectionModel().selectFirst();
        currentTableName = productTypeComboBox.getValue();

        initializeChoiceBoxes(productTypes);

        // Add listeners
        productTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        currentTableName = newValue;
                        loadProducts(currentTableName);
                    }
                }
        );

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterProducts(newValue);
        });

        // Add listener for table selection to auto-fill product IDs
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        autoFillProductId(newSelection.getId());
                    }
                }
        );

        loadProducts(currentTableName);
    }

    private void initializeChoiceBoxes(ObservableList<String> productTypes) {
        ingredientTable1.setItems(productTypes);
        ingredientTable2.setItems(productTypes);
        ingredientTable3.setItems(productTypes);

        ingredientTable1.getSelectionModel().selectFirst();
        ingredientTable2.getSelectionModel().selectFirst();
        ingredientTable3.getSelectionModel().selectFirst();
    }

    // Modified method to properly set the burger
    public void setBurgerID(int burgerID) {
        this.burgerID = burgerID;
        System.out.println("Burger ID set to: " + burgerID);
    }

    // Modified method to store the complete burger product and extract ID
    public void setCurrentBurgerProduct(Product product) {
        this.currentBurgerProduct = product;

        if (product != null) {
            // Get the burger ID from database using product name or other identifier
            this.burgerID = getBurgerIdFromDatabase(product);

            // Update UI to show current burger info
            updateBurgerDisplay();

            System.out.println("Current burger set: " + product.getProductName() + " (ID: " + burgerID + ")");
        } else {
            this.burgerID = 0;
            this.currentBurgerProduct = null;
            updateBurgerDisplay();
        }
    }

    // New method to get burger ID from database
    private int getBurgerIdFromDatabase(Product product) {
        try {
            // Assuming you have a way to get the burger ID from the product
            // This might need to be adjusted based on your database schema
            String sql = "SELECT burger_id FROM burger WHERE burger_name = ? AND burger_price = ?";

            try (Connection conn = databaseDAO.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, product.getProductName());
                stmt.setInt(2, product.getProductPrice());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("burger_id");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting burger ID: " + e.getMessage());
            e.printStackTrace();
        }

        return 0; // Return 0 if not found
    }

    // New method to update the burger display in UI
    private void updateBurgerDisplay() {
        if (currentBurgerLabel != null) {
            if (currentBurgerProduct != null && burgerID > 0) {
                currentBurgerLabel.setText("Current Burger: " + currentBurgerProduct.getProductName() + " (ID: " + burgerID + ")");
                currentBurgerLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
            } else {
                currentBurgerLabel.setText("No burger selected");
                currentBurgerLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    public void setDatabaseManager(DatabaseManager databaseDAO) {
        this.databaseDAO = databaseDAO;
    }

    @FXML
    void handleAddBurgerIngredient(ActionEvent event) {
        System.out.println("=== handleAddBurgerIngredient called ===");
        System.out.println("Current burger ID: " + burgerID);
        System.out.println("Current burger product: " + (currentBurgerProduct != null ? currentBurgerProduct.getProductName() : "null"));

        if (burgerID <= 0) {
            showAlert(Alert.AlertType.ERROR, "Invalid Burger", "No burger selected. Please select a burger first.");
            return;
        }

        try {
            boolean anySuccess = false;
            Set<String> processedProducts = new HashSet<>(); // Track "table-productId" combinations
            StringBuilder successMessages = new StringBuilder();
            StringBuilder errorMessages = new StringBuilder();

            // Create arrays for easier processing
            TextField[] productIdFields = {productId1, productId2, productId3};
            TextField[] countFields = {count1, count2, count3};
            ChoiceBox<String>[] productTableChoices = new ChoiceBox[]{ingredientTable1, ingredientTable2, ingredientTable3};

            for (int i = 0; i < productIdFields.length; i++) {
                String fieldValue = productIdFields[i].getText().trim();

                // Skip empty fields
                if (fieldValue.isEmpty()) {
                    continue;
                }

                try {
                    int productId = Integer.parseInt(fieldValue);
                    String tableType = productTableChoices[i].getValue();

                    // Get count value (default to 1 if empty)
                    int count = 1;
                    String countValue = countFields[i].getText().trim();
                    if (!countValue.isEmpty()) {
                        try {
                            count = Integer.parseInt(countValue);
                            if (count <= 0) {
                                errorMessages.append("Product ").append(i + 1).append(": Count must be greater than 0.\n");
                                continue;
                            }
                        } catch (NumberFormatException e) {
                            errorMessages.append("Product ").append(i + 1).append(": Invalid count format.\n");
                            continue;
                        }
                    }

                    if (tableType == null || tableType.isEmpty()) {
                        errorMessages.append("Product ").append(i + 1).append(": No table type selected.\n");
                        continue;
                    }

                    // Create unique identifier for this combination
                    String productKey = tableType + "-" + productId;

                    if (processedProducts.contains(productKey)) {
                        errorMessages.append("Product ").append(i + 1).append(": Duplicate entry (").append(tableType).append(" ID: ").append(productId).append(").\n");
                        continue;
                    }

                    // Validate that product exists in the specified table
                    if (!validateProductExists(productId, tableType)) {
                        errorMessages.append("Product ").append(i + 1).append(": Product ID ").append(productId).append(" does not exist in ").append(tableType).append(" table.\n");
                        continue;
                    }

                    // Check if ingredient is already added to this burger
                    if (isIngredientAlreadyAdded(burgerID, productId, tableType)) {
                        errorMessages.append("Product ").append(i + 1).append(": Ingredient already exists in this burger.\n");
                        continue;
                    }

                    // Add ingredient to burger with specified count
                    if (addIngredientToBurger(burgerID, productId, tableType, count)) {
                        processedProducts.add(productKey);
                        successMessages.append("Successfully added ").append(count).append("x ").append(tableType).append(" (ID: ").append(productId).append(") to burger.\n");
                        anySuccess = true;
                    } else {
                        errorMessages.append("Product ").append(i + 1).append(": Failed to add ").append(tableType).append(" (ID: ").append(productId).append(") to burger.\n");
                    }

                } catch (NumberFormatException e) {
                    errorMessages.append("Product ").append(i + 1).append(": Invalid product ID format.\n");
                }
            }

            // Show results
            if (anySuccess) {
                if (errorMessages.length() > 0) {
                    showAlert(Alert.AlertType.WARNING, "Partial Success",
                            successMessages.toString() + "\nWarnings/Errors:\n" + errorMessages.toString());
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "Success", successMessages.toString());
                }
                clearFields();

                // Close the window after successful addition
                closeWindow();

            } else {
                if (errorMessages.length() > 0) {
                    showAlert(Alert.AlertType.ERROR, "Failed to Add Ingredients", errorMessages.toString());
                } else {
                    showAlert(Alert.AlertType.WARNING, "No Action Taken", "No valid ingredients were provided to add.");
                }
            }

        } catch (Exception e) {
            System.err.println("Error in handleAddBurgerIngredient: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while adding ingredients: " + e.getMessage());
        }
    }

    // New method to handle Cancel button
    @FXML
    void handleCancel(ActionEvent event) {
        closeWindow();
    }

    // Helper method to close the current window
    private void closeWindow() {
        try {
            // Get the current stage from any UI component
            Stage stage = null;

            // Try to get stage from various components
            if (cancelButton != null) {
                stage = (Stage) cancelButton.getScene().getWindow();
            } else if (productTable != null) {
                stage = (Stage) productTable.getScene().getWindow();
            } else if (currentBurgerLabel != null) {
                stage = (Stage) currentBurgerLabel.getScene().getWindow();
            }

            // If we found a stage, close it
            if (stage != null) {
                stage.close();
                System.out.println("Window closed successfully");
            } else {
                System.err.println("Could not find stage to close");
            }
        } catch (Exception e) {
            System.err.println("Error closing window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validateProductExists(int productId, String tableType) {
        try {
            String columnName = getIngredientIdColumn(tableType);
            String sql = "SELECT COUNT(*) FROM " + tableType + " WHERE " + columnName + " = ?";
            return databaseDAO.executeCountQuery(sql, productId) > 0;
        } catch (Exception e) {
            System.err.println("Error validating product existence: " + e.getMessage());
            return false;
        }
    }

    private boolean isIngredientAlreadyAdded(int burgerId, int productId, String tableType) {
        try {
            String burgerTableName = getBurgerTableName(tableType);
            String sql = "SELECT COUNT(*) FROM " + burgerTableName + " WHERE burger_id = ? AND " + getIngredientIdColumn(tableType) + " = ?";
            return databaseDAO.executeCountQuery(sql, burgerId, productId) > 0;
        } catch (Exception e) {
            System.err.println("Error checking if ingredient already exists: " + e.getMessage());
            return false;
        }
    }

    private boolean addIngredientToBurger(int burgerId, int productId, String tableType, int count) {
        try {
            String burgerTableName = getBurgerTableName(tableType);
            String ingredientColumn = getIngredientIdColumn(tableType);
            String countColumn = getCountColumnName(tableType);

            String sql = "INSERT INTO " + burgerTableName + " (burger_id, " + ingredientColumn + ", " + countColumn + ") VALUES (?, ?, ?)";
            return databaseDAO.executeUpdate(sql, burgerId, productId, count) > 0;
        } catch (Exception e) {
            System.err.println("Error adding ingredient to burger: " + e.getMessage());
            return false;
        }
    }

    private String getCountColumnName(String ingredientType) {
        switch (ingredientType.toLowerCase()) {
            case "meat":
                return "burger_meat_count";
            case "vegetable":
                return "burger_vegetable_count";
            case "sauce":
                return "burger_sauce_count";
            default:
                throw new IllegalArgumentException("Unknown ingredient type: " + ingredientType);
        }
    }

    private String getBurgerTableName(String ingredientType) {
        switch (ingredientType.toLowerCase()) {
            case "meat":
                return "burger_meat";
            case "vegetable":
                return "burger_vegetable";
            case "sauce":
                return "burger_sauce";
            default:
                throw new IllegalArgumentException("Unknown ingredient type: " + ingredientType);
        }
    }

    private String getIngredientIdColumn(String ingredientType) {
        switch (ingredientType.toLowerCase()) {
            case "meat":
                return "meat_id";
            case "vegetable":
                return "vegetable_id";
            case "sauce":
                return "sauce_id";
            default:
                throw new IllegalArgumentException("Unknown ingredient type: " + ingredientType);
        }
    }

    private void clearFields() {
        productId1.clear();
        productId2.clear();
        productId3.clear();

        count1.clear();
        count2.clear();
        count3.clear();

        // Reset choice boxes to first item
        ingredientTable1.getSelectionModel().selectFirst();
        ingredientTable2.getSelectionModel().selectFirst();
        ingredientTable3.getSelectionModel().selectFirst();
    }

    private void autoFillProductId(int selectedProductId) {
        // Find the first empty product ID field and fill it
        if (productId1.getText().trim().isEmpty()) {
            productId1.setText(String.valueOf(selectedProductId));
        } else if (productId2.getText().trim().isEmpty()) {
            productId2.setText(String.valueOf(selectedProductId));
        } else if (productId3.getText().trim().isEmpty()) {
            productId3.setText(String.valueOf(selectedProductId));
        }
    }

    private void loadProducts(String tableName) {
        try (Connection conn = new DatabaseManager().getConnection()) {
            String query = "SELECT * FROM " + tableName;
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            List<ProductItem> items = new ArrayList<>();
            while (rs.next()) {
                int id = rs.getInt(tableName + "_id");
                String name = rs.getString(tableName + "_name");
                String nameSwedish = rs.getString(tableName + "_name_swedish");
                String description = rs.getString(tableName + "_description");
                String descriptionSwedish = rs.getString(tableName + "_description_swedish");
                int price = rs.getInt(tableName + "_price");
                int stock = rs.getInt(tableName + "_stock");
                String dietRestriction = rs.getString(tableName + "_diet_restriction");

                items.add(new ProductItem(id, name, nameSwedish, description,
                        descriptionSwedish, price, stock, dietRestriction));
            }

            allProducts = FXCollections.observableArrayList(items);
            filteredProducts = FXCollections.observableArrayList(allProducts);
            productTable.setItems(filteredProducts);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Could not load products from the database: " + e.getMessage());
        }
    }

    private void filterProducts(String searchText) {
        if (allProducts == null) return;

        if (searchText == null || searchText.trim().isEmpty()) {
            filteredProducts.setAll(allProducts);
        } else {
            String lowerCaseFilter = searchText.toLowerCase();
            filteredProducts.clear();

            for (MealAddProductController.ProductItem product : allProducts) {
                if (product.getName().toLowerCase().contains(lowerCaseFilter) ||
                        product.getNameSwedish().toLowerCase().contains(lowerCaseFilter) ||
                        product.getDescription().toLowerCase().contains(lowerCaseFilter)) {
                    filteredProducts.add(product);
                }
            }
        }
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        filterProducts(searchField.getText());
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type, content, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}