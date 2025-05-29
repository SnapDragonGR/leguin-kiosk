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

import org.example.*;

public class MealAddProductController implements Initializable {
    @FXML private TextField productId1;
    @FXML private TextField productId2;
    @FXML private TextField productId3;
    @FXML private TextField productId4;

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

    public void setMealId(int mealId) {
        this.mealId = mealId;
    }

    @FXML
    public void handleAddMealProduct(ActionEvent event) {
        System.out.println("=== handleAddMealProduct called ===");
        try {
            boolean anySuccess = false;
            Set<String> processedProducts = new HashSet<>(); // Track "table-id" combinations
            String[] fieldValues = {
                    productId1.getText().trim(),
                    productId2.getText().trim(),
                    productId3.getText().trim(),
                    productId4.getText().trim()
            };

            for (int i = 0; i < fieldValues.length; i++) {
                String fieldValue = fieldValues[i];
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
                            // NEW: Use the currently selected category instead of searching all tables
                            productId = Integer.parseInt(fieldValue);
                            tableType = (String) productTypeComboBox.getValue();

                            if (tableType == null) {
                                showAlert(Alert.AlertType.WARNING, "No Category Selected",
                                        "Please select a category from the dropdown first.");
                                continue;
                            }

                            System.out.println("Using selected category: " + tableType + " for product ID: " + productId);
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
            } else {
                showAlert(Alert.AlertType.WARNING, "No Products Added",
                        "Please enter at least one valid product.");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "An error occurred: " + e.getMessage());
        }
        System.out.println("=== End of handleAddMealProduct ===");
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

    // Update your existing findProductType method to use the new doesProductExist method
    private String findProductType(int productId) {
        String[] productTypes = {"burger", "drink", "fries", "sauce", "nugget", "dessert"};

        System.out.println("Looking for product ID: " + productId + " in all tables");

        for (String productType : productTypes) {
            System.out.println("Checking table: " + productType);
            if (doesProductExist(productType, productId)) {
                System.out.println("Found product ID " + productId + " in table: " + productType);
                return productType;
            }
        }
        System.out.println("Product ID " + productId + " not found in any table");
        return null;
    }
}