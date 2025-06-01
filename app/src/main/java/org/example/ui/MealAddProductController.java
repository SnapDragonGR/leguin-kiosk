package org.example.ui;

import java.net.URL;
import java.sql.*;
import java.util.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import org.example.*;

public class MealAddProductController implements Initializable {
    @FXML private TextField productId1;
    @FXML private TextField productId2;
    @FXML private TextField productId3;
    @FXML private TextField productId4;

    // Add the ChoiceBox fields from FXML
    @FXML private ChoiceBox<String> productTable1;
    @FXML private ChoiceBox<String> productTable2;
    @FXML private ChoiceBox<String> productTable3;
    @FXML private ChoiceBox<String> productTable4;

    @FXML private ComboBox<String> productTypeComboBox;
    @FXML private TextField searchField;
    @FXML private TableView<ProductItem> productTable;
    @FXML private TableColumn<ProductItem, Integer> idColumn;
    @FXML private TableColumn<ProductItem, String> nameColumn;
    @FXML private TableColumn<ProductItem, String> nameSwedishColumn;
    @FXML private TableColumn<ProductItem, String> descriptionColumn;
    @FXML private TableColumn<ProductItem, String> descriptionSwedishColumn;
    @FXML private TableColumn<ProductItem, Integer> priceColumn;
    @FXML private TableColumn<ProductItem, Integer> stockColumn;
    @FXML private TableColumn<ProductItem, String> dietColumn;

    // Add Cancel button reference
    @FXML private Button cancelButton;

    private int mealId;
    private String currentTableName;
    private ObservableList<ProductItem> allProducts;
    private ObservableList<ProductItem> filteredProducts;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Set up table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("nameSwedish"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("descriptionSwedish"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        dietColumn.setCellValueFactory(new PropertyValueFactory<>("dietRestriction"));

        // Set up product type combo box
        ObservableList<String> productTypes = FXCollections.observableArrayList(
                "burger", "drink", "fries", "sauce", "nugget", "dessert"
        );
        productTypeComboBox.setItems(productTypes);
        productTypeComboBox.getSelectionModel().selectFirst();
        currentTableName = productTypeComboBox.getValue();

        // Initialize the ChoiceBox elements with the same product types
        initializeChoiceBoxes(productTypes);

        // Add listener to combo box to reload products when selection changes
        productTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        currentTableName = newValue;
                        loadProducts(currentTableName);
                    }
                }
        );

        // Add listener to search field
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filterProducts(newValue);
        });

        // Initialize products with default selected table
        loadProducts(currentTableName);

        // Add listener for table selection to auto-fill product IDs
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        autoFillProductId(newSelection.getId());
                    }
                }
        );
    }

    private void initializeChoiceBoxes(ObservableList<String> productTypes) {
        // Initialize all ChoiceBox elements with product types
        productTable1.setItems(productTypes);
        productTable2.setItems(productTypes);
        productTable3.setItems(productTypes);
        productTable4.setItems(productTypes);

        // Set default selections
        productTable1.getSelectionModel().selectFirst();
        productTable2.getSelectionModel().selectFirst();
        productTable3.getSelectionModel().selectFirst();
        productTable4.getSelectionModel().selectFirst();
    }

    public void setMealId(int mealId) {
        this.mealId = mealId;
    }

    @FXML
    public void handleAddMealProduct(ActionEvent event) {
        System.out.println("=== handleAddMealProduct called ===");
        try {
            boolean anySuccess = false;
            Set<String> processedProducts = new HashSet<>(); // Track "table-id" combinations

            // Create arrays for easier processing
            TextField[] productIdFields = {productId1, productId2, productId3, productId4};
            ChoiceBox<String>[] productTableChoices = new ChoiceBox[]{productTable1, productTable2, productTable3, productTable4};

            for (int i = 0; i < productIdFields.length; i++) {
                String fieldValue = productIdFields[i].getText().trim();

                if (!fieldValue.isEmpty()) {
                    try {
                        String tableType = null;
                        int productId;

                        // Check if format is "table-id" (e.g., "drink-1")
                        if (fieldValue.contains("-")) {
                            String[] parts = fieldValue.split("-");
                            if (parts.length == 2) {
                                tableType = parts[0].toLowerCase();
                                productId = Integer.parseInt(parts[1]);

                                // Validate table type
                                String[] validTables = {"burger", "drink", "fries", "sauce", "nugget", "dessert"};
                                boolean validTable = false;
                                for (String validTableName : validTables) {
                                    if (validTableName.equals(tableType)) {
                                        validTable = true;
                                        break;
                                    }
                                }
                                if (!validTable) {
                                    showAlert(Alert.AlertType.ERROR, "Invalid Input",
                                            "Invalid table type '" + tableType + "' in field " + (i + 1) +
                                                    "\nValid formats: burger-1, drink-2, fries-3, etc.");
                                    continue;
                                }
                            } else {
                                throw new NumberFormatException("Invalid format");
                            }
                        } else {
                            // Use the selected table type from the corresponding ChoiceBox
                            productId = Integer.parseInt(fieldValue);
                            tableType = productTableChoices[i].getValue();

                            if (tableType == null || tableType.isEmpty()) {
                                showAlert(Alert.AlertType.WARNING, "No Table Selected",
                                        "Please select a table type for product " + (i + 1) + ".");
                                continue;
                            }

                            System.out.println("Using selected table: " + tableType + " for product ID: " + productId);
                        }

                        if (tableType == null) {
                            showAlert(Alert.AlertType.WARNING, "Product Not Found",
                                    "Product ID " + productId + " not found in any table");
                            continue;
                        }

                        String productKey = tableType + "-" + productId;

                        // Check for duplicates
                        if (processedProducts.contains(productKey)) {
                            System.out.println("Skipping duplicate: " + productKey);
                            continue;
                        }

                        processedProducts.add(productKey);
                        System.out.println("Processing: " + productKey);

                        if (addProductToMealFromTable(productId, tableType)) {
                            anySuccess = true;
                        }
                    } catch (NumberFormatException e) {
                        showAlert(Alert.AlertType.ERROR, "Invalid Input",
                                "Field " + (i + 1) + " contains invalid format: " + fieldValue +
                                        "\nUse either: '123' or 'table-123' (e.g., 'drink-1')");
                    }
                }
            }

            if (anySuccess) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Products added to meal successfully!");
                clearProductFields();

                // Close the window after successful addition
                closeWindow();

            } else {
                showAlert(Alert.AlertType.WARNING, "No Products Added",
                        "Please enter at least one valid product.");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "An error occurred: " + e.getMessage());
        }
        System.out.println("=== End of handleAddMealProduct ===");
    }

    // New method to handle Cancel button
    @FXML
    public void handleCancel(ActionEvent event) {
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
            } else if (productTypeComboBox != null) {
                stage = (Stage) productTypeComboBox.getScene().getWindow();
            } else if (searchField != null) {
                stage = (Stage) searchField.getScene().getWindow();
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

    @FXML
    public void handleSearch(ActionEvent event) {
        filterProducts(searchField.getText());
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
        if (searchText == null || searchText.isEmpty()) {
            productTable.setItems(allProducts);
            return;
        }

        String lowerCaseFilter = searchText.toLowerCase();
        List<ProductItem> filteredList = new ArrayList<>();

        for (ProductItem item : allProducts) {
            if (item.getName().toLowerCase().contains(lowerCaseFilter) ||
                    item.getNameSwedish().toLowerCase().contains(lowerCaseFilter) ||
                    String.valueOf(item.getId()).contains(lowerCaseFilter)) {
                filteredList.add(item);
            }
        }

        filteredProducts = FXCollections.observableArrayList(filteredList);
        productTable.setItems(filteredProducts);
    }

    private void autoFillProductId(int productId) {
        // Find the first empty field and fill it
        if (productId1.getText().isEmpty()) {
            productId1.setText(String.valueOf(productId));
        } else if (productId2.getText().isEmpty()) {
            productId2.setText(String.valueOf(productId));
        } else if (productId3.getText().isEmpty()) {
            productId3.setText(String.valueOf(productId));
        } else if (productId4.getText().isEmpty()) {
            productId4.setText(String.valueOf(productId));
        }
    }

    private void clearProductFields() {
        productId1.clear();
        productId2.clear();
        productId3.clear();
        productId4.clear();

        // Reset ChoiceBox selections to default
        productTable1.getSelectionModel().selectFirst();
        productTable2.getSelectionModel().selectFirst();
        productTable3.getSelectionModel().selectFirst();
        productTable4.getSelectionModel().selectFirst();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type, content, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // Inner class for table items
    public static class ProductItem {
        private final int id;
        private final String name;
        private final String nameSwedish;
        private final String description;
        private final String descriptionSwedish;
        private final int price;
        private final int stock;
        private final String dietRestriction;

        public ProductItem(int id, String name, String nameSwedish, String description,
                           String descriptionSwedish, int price, int stock, String dietRestriction) {
            this.id = id;
            this.name = name;
            this.nameSwedish = nameSwedish;
            this.description = description;
            this.descriptionSwedish = descriptionSwedish;
            this.price = price;
            this.stock = stock;
            this.dietRestriction = dietRestriction;
        }

        // Getters
        public int getId() { return id; }
        public String getName() { return name; }
        public String getNameSwedish() { return nameSwedish; }
        public String getDescription() { return description; }
        public String getDescriptionSwedish() { return descriptionSwedish; }
        public int getPrice() { return price; }
        public int getStock() { return stock; }
        public String getDietRestriction() { return dietRestriction; }
    }

    private boolean addProductToMealFromTable(int productId, String tableType) {
        System.out.println("Adding product ID " + productId + " from table " + tableType + " to meal " + mealId);

        // Verify the product exists in the specified table
        if (!doesProductExist(tableType, productId)) {
            System.out.println("Product ID " + productId + " not found in table " + tableType);
            return false;
        }

        int stock = 1; // Default stock of 1 for each product in the meal

        // Use the NEW method that accepts productType parameter
        return MealsCRUD.addProductToMeal(mealId, productId, stock, tableType);
    }

    private boolean doesProductExist(String tableName, int productId) {
        try (Connection conn = new DatabaseManager().getConnection()) {
            String query = "SELECT 1 FROM " + tableName + " WHERE " + tableName + "_id = ?";
            System.out.println("Executing: " + query + " with productId: " + productId);

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error checking product existence: " + e.getMessage());
            return false;
        }
    }
}