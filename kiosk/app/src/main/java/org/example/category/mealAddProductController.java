package org.example.category;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.DBConnection_1;

import java.net.URL;
import java.sql.*;
import java.util.*;

public class mealAddProductController implements Initializable {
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
    @FXML private TableColumn<ProductItem, Double> priceColumn;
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
                "burger", "bread", "burger_meat", "drink", "fries", "sauce",
                "vegetable", "nugget", "dessert"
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
        try {
            boolean anySuccess = false;

            if (!productId1.getText().isEmpty()) {
                int productId = Integer.parseInt(productId1.getText());
                if (addProductToMeal(productId)) {
                    anySuccess = true;
                }
            }

            if (!productId2.getText().isEmpty()) {
                int productId = Integer.parseInt(productId2.getText());
                if (addProductToMeal(productId)) {
                    anySuccess = true;
                }
            }

            if (!productId3.getText().isEmpty()) {
                int productId = Integer.parseInt(productId3.getText());
                if (addProductToMeal(productId)) {
                    anySuccess = true;
                }
            }

            if (!productId4.getText().isEmpty()) {
                int productId = Integer.parseInt(productId4.getText());
                if (addProductToMeal(productId)) {
                    anySuccess = true;
                }
            }

            if (anySuccess) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Products added to meal successfully!");
                clearProductFields();
            } else {
                showAlert(Alert.AlertType.WARNING, "No Products Added", "Please enter at least one valid product ID.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please enter valid numeric product IDs.");
        }
    }

    @FXML
    public void handleSearch(ActionEvent event) {
        filterProducts(searchField.getText());
    }

    private boolean addProductToMeal(int productId) {
        int stock = 1; // Default stock of 1 for each product in the meal
        String tableName = "meal_" + currentTableName;
        return mealsCRUD.addProductMeal(tableName, currentTableName, mealId, productId, stock);
    }

    private void loadProducts(String tableName) {
        try (Connection conn = DBConnection_1.getConnection()) {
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
                double price = rs.getDouble(tableName + "_price");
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
        private final double price;
        private final int stock;
        private final String dietRestriction;

        public ProductItem(int id, String name, String nameSwedish, String description,
                           String descriptionSwedish, double price, int stock, String dietRestriction) {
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
        public double getPrice() { return price; }
        public int getStock() { return stock; }
        public String getDietRestriction() { return dietRestriction; }
    }
}