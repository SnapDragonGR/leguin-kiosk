package org.example.ui;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import org.example.*;

public class AdminMenuController implements Initializable, RefreshableController {
    private DatabaseManager databaseDAO;

    // Meal related fields
    @FXML
    private ComboBox<String> mealTypeComboBox;
    @FXML
    private TextField mealSearchField;
    @FXML
    private TableView<MealData> mealTable;
    @FXML
    private TableColumn<MealData, String> mealIdColumn;
    @FXML
    private TableColumn<MealData, String> mealNameColumn;
    @FXML
    private TableColumn<MealData, String> mealNameSwedishColumn;
    @FXML
    private TableColumn<MealData, String> mealDescriptionColumn;
    @FXML
    private TableColumn<MealData, String> mealDescriptionSwedishColumn;
    @FXML
    private TableColumn<MealData, String> mealPriceColumn;
    @FXML
    private TableColumn<MealData, String> mealStockColumn;
    @FXML
    private TableColumn<MealData, String> mealDietColumn;
    @FXML
    private Button mealDeleteButton;
    @FXML
    private Button mealEditButton;
    @FXML
    private Button createMealButton;
    private ObservableList<MealData> mealList;

    // Product related fields
    @FXML
    private ComboBox<String> productTypeComboBox;
    @FXML
    private TextField productSearchField;
    @FXML
    private TableView<ProductItem> productTable;
    @FXML
    private TableColumn<ProductItem, Integer> productIdColumn;
    @FXML
    private TableColumn<ProductItem, String> productNameColumn;
    @FXML
    private TableColumn<ProductItem, String> productNameSwedishColumn;
    @FXML
    private TableColumn<ProductItem, String> productDescriptionColumn;
    @FXML
    private TableColumn<ProductItem, String> productDescriptionSwedishColumn;
    @FXML
    private TableColumn<ProductItem, Integer> productPriceColumn;
    @FXML
    private TableColumn<ProductItem, Integer> productStockColumn;
    @FXML
    private TableColumn<ProductItem, String> productDietColumn;
    @FXML
    private TableColumn<ProductItem, String> productImageColumn;
    @FXML
    private Button productDeleteButton;
    @FXML
    private Button productEditButton;
    @FXML
    private Button createProductButton;
    private ObservableList<ProductItem> allProducts;
    private ObservableList<ProductItem> filteredProducts;
    private String currentTableName = "burger";

    // Tab references
    @FXML
    private Tab productsTab;
    @FXML
    private Tab mealsTab;
    @FXML
    private AnchorPane productsContent;
    @FXML
    private AnchorPane mealsContent;
    @FXML
    private Button logoutButton;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        databaseDAO = new DatabaseManager();
        mealList = FXCollections.observableArrayList();

        // Setup meal functionality
        setupMealTable();
        setupMealComboBox();
        loadAllMeals();

        // Setup product functionality
        setupProductTable();
        setupProductComboBox();
        loadProducts(currentTableName);

        // Setup button listeners for meals
        mealTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                boolean hasSelection = newSelection != null;
                mealDeleteButton.setDisable(!hasSelection);
                mealEditButton.setDisable(!hasSelection);
            }
        );

        // Setup button listeners for products
        productTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                boolean hasSelection = newSelection != null;
                productDeleteButton.setDisable(!hasSelection);
                productEditButton.setDisable(!hasSelection);
            }
        );

        // Initially disable buttons
        mealDeleteButton.setDisable(true);
        mealEditButton.setDisable(true);
        productDeleteButton.setDisable(true);
        productEditButton.setDisable(true);
    }

    // =========================== MEAL FUNCTIONALITY ===========================
    private void setupMealTable() {
        mealIdColumn.setCellValueFactory(new PropertyValueFactory<>("mealId"));
        mealNameColumn.setCellValueFactory(new PropertyValueFactory<>("mealName"));
        mealNameSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("mealNameSwedish"));
        mealDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("mealDescription"));
        mealDescriptionSwedishColumn.setCellValueFactory(
            new PropertyValueFactory<>("mealDescriptionSwedish"));
        mealPriceColumn.setCellValueFactory(new PropertyValueFactory<>("mealPrice"));
        mealStockColumn.setCellValueFactory(new PropertyValueFactory<>("mealStock"));
        mealDietColumn.setCellValueFactory(new PropertyValueFactory<>("mealDietRestriction"));

        mealTable.setItems(mealList);
    }

    private void setupMealComboBox() {
        ObservableList<String> categories = FXCollections.observableArrayList(
            "All Meals",
            "Kids Size",
            "Regular Size",
            "Vegetarian",
            "Vegan",
            "Gluten-Free"
        );
        mealTypeComboBox.setItems(categories);
        mealTypeComboBox.setValue("All Meals");
    }

    private void loadAllMeals() {
        try {
            List<Map<String, Object>> meals = databaseDAO.getTableData("meal");
            mealList.clear();

            for (Map<String, Object> meal : meals) {
                int mealId = ((Number) meal.get("meal_id")).intValue();
                int mealPrice = ((Number) meal.get("meal_price")).intValue();
                int mealStock = ((Number) meal.get("meal_stock")).intValue();
                int kidsSizeValue = ((Number) meal.get("kids_size_meal")).intValue();

                MealData mealData = new MealData(
                    mealId,
                    (String) meal.get("meal_name"),
                    (String) meal.get("meal_name_swedish"),
                    (String) meal.get("meal_description"),
                    (String) meal.get("meal_description_swedish"),
                    mealPrice,
                    mealStock,
                    (String) meal.get("meal_diet_restriction"),
                    kidsSizeValue == 1
                );
                mealList.add(mealData);
            }
        } catch (SQLException e) {
            showError("Error loading meals",
                "Failed to load meals from database: " + e.getMessage());
        } catch (ClassCastException e) {
            showError("Data Type Error", "Error processing meal data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleMealSearch() {
        String searchText = mealSearchField.getText().toLowerCase().trim();
        String selectedCategory = mealTypeComboBox.getValue();

        try {
            List<Map<String, Object>> allMeals = databaseDAO.getTableData("meal");
            mealList.clear();

            for (Map<String, Object> meal : allMeals) {
                String mealName = ((String) meal.get("meal_name")).toLowerCase();
                String mealNameSwedish = meal.get("meal_name_swedish") != null ?
                    ((String) meal.get("meal_name_swedish")).toLowerCase() : "";
                String dietRestriction = (String) meal.get("meal_diet_restriction");

                int kidsSizeValue = ((Number) meal.get("kids_size_meal")).intValue();
                boolean isKidsSize = kidsSizeValue == 1;

                boolean matchesSearch =
                    searchText.isEmpty()
                        || mealName.contains(searchText)
                        || mealNameSwedish.contains(searchText);

                boolean matchesCategory = true;
                if (!"All Meals".equals(selectedCategory)) {
                    switch (selectedCategory) {
                        case "Kids Size":
                            matchesCategory = isKidsSize;
                            break;
                        case "Regular Size":
                            matchesCategory = !isKidsSize;
                            break;
                        case "Vegetarian":
                            matchesCategory =
                                dietRestriction != null
                                    && dietRestriction.toLowerCase().contains("vegetarian");
                            break;
                        case "Vegan":
                            matchesCategory =
                                dietRestriction != null
                                    && dietRestriction.toLowerCase().contains("vegan");
                            break;
                        case "Gluten-Free":
                            matchesCategory =
                                dietRestriction != null
                                    && dietRestriction.toLowerCase().contains("gluten-free");
                            break;
                    }
                }

                if (matchesSearch && matchesCategory) {
                    int mealId = ((Number) meal.get("meal_id")).intValue();
                    int mealPrice = ((Number) meal.get("meal_price")).intValue();
                    int mealStock = ((Number) meal.get("meal_stock")).intValue();

                    MealData mealData = new MealData(
                        mealId,
                        (String) meal.get("meal_name"),
                        (String) meal.get("meal_name_swedish"),
                        (String) meal.get("meal_description"),
                        (String) meal.get("meal_description_swedish"),
                        mealPrice,
                        mealStock,
                        (String) meal.get("meal_diet_restriction"),
                        isKidsSize
                    );
                    mealList.add(mealData);
                }
            }
        } catch (SQLException e) {
            showError("Search Error", "Failed to search meals: " + e.getMessage());
        } catch (ClassCastException e) {
            showError("Data Type Error", "Error processing search results: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCreateMeal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MealAdd.fxml"));
            Parent root = loader.load();

            Stage mealStage = new Stage();
            mealStage.setTitle("Create New Meal");
            mealStage.setScene(new Scene(root));
            mealStage.initModality(Modality.APPLICATION_MODAL);
            mealStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            mealStage.setOnHidden(e -> loadAllMeals());
            mealStage.showAndWait();

        } catch (IOException e) {
            showAlert("FXML Error",
                "Could not open meal creation view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }


    @FXML
    private void handleLogout(ActionEvent event) {
        // Show confirmation dialog
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout Confirmation");
        confirmAlert.setHeaderText("Are you sure you want to logout?");
        confirmAlert.setContentText("You will be returned to the welcome screen.");

        // Customize the buttons
        ButtonType yesButton = new ButtonType("Yes, Logout");
        ButtonType noButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {
            try {
                // Load the welcome screen
                FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
                Parent welcomeRoot = loader.load();

                // Get the current stage
                Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();

                // Create new scene with welcome screen
                Scene welcomeScene = new Scene(welcomeRoot);
                currentStage.setScene(welcomeScene);
                currentStage.setTitle("LeGuin - Welcome");

                // Center the stage on screen
                currentStage.centerOnScreen();

                // Show success message briefly
                showLogoutSuccessMessage();

            } catch (IOException e) {
                showAlert("Navigation Error",
                    "Could not return to welcome screen",
                    "Error: " + e.getMessage(),
                    Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    /**
     * Shows a brief success message for logout
     */
    private void showLogoutSuccessMessage() {
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Logout Successful");
        successAlert.setHeaderText(null);
        successAlert.setContentText("You have been logged out successfully.");

        // Auto-close the alert after 1.5 seconds
        javafx.concurrent.Task<Void> task = new javafx.concurrent.Task<Void>() {
            @Override
            protected Void call() throws Exception {
                Thread.sleep(1500);
                return null;
            }

            @Override
            protected void succeeded() {
                javafx.application.Platform.runLater(() -> {
                    if (successAlert.isShowing()) {
                        successAlert.close();
                    }
                });
            }
        };

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();

        successAlert.show();
    }

    @FXML
    private void handleMealEdit() {
        MealData selectedMeal = mealTable.getSelectionModel().getSelectedItem();
        if (selectedMeal == null) {
            showWarning("No Selection", "Please select a meal to edit.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/EditMeal.fxml"));
            Parent root = loader.load();

            EditMealController editController = loader.getController();
            editController.setMealData(selectedMeal);
            editController.setParentController(this);

            Stage editStage = new Stage();
            editStage.setTitle("Edit Meal");
            editStage.setScene(new Scene(root));
            editStage.initModality(Modality.WINDOW_MODAL);
            editStage.initOwner(mealTable.getScene().getWindow());
            editStage.setOnHidden(e -> loadAllMeals());
            editStage.showAndWait();
        } catch (IOException e) {
            showError("Error", "Failed to open edit window: " + e.getMessage());
        }
    }

    @FXML
    private void handleMealDelete() {
        MealData selectedMeal = mealTable.getSelectionModel().getSelectedItem();
        if (selectedMeal == null) {
            showWarning("No Selection", "Please select a meal to delete.");
            return;
        }

        try {
            FXMLLoader loader =
                new FXMLLoader(getClass().getResource("/fxml/DeleteMealConfirmation.fxml"));
            Parent root = loader.load();

            DeleteConfirmationMealController deleteController = loader.getController();
            deleteController.setMealData(selectedMeal);
            deleteController.setParentController(this);

            Stage deleteStage = new Stage();
            deleteStage.setTitle("Confirm Delete");
            deleteStage.setScene(new Scene(root));
            deleteStage.initModality(Modality.WINDOW_MODAL);
            deleteStage.initOwner(mealTable.getScene().getWindow());
            deleteStage.setOnHidden(e -> loadAllMeals());
            deleteStage.showAndWait();
        } catch (IOException e) {
            showError("Error", "Failed to open delete confirmation: " + e.getMessage());
        }
    }

    // =========================== PRODUCT FUNCTIONALITY ===========================
    private void setupProductTable() {
        allProducts = FXCollections.observableArrayList();
        filteredProducts = FXCollections.observableArrayList();

        productIdColumn.setCellValueFactory(cellData -> cellData.getValue().id.asObject());
        productNameColumn.setCellValueFactory(cellData -> cellData.getValue().name);
        productNameSwedishColumn.setCellValueFactory(cellData -> cellData.getValue().nameSwedish);
        productDescriptionColumn.setCellValueFactory(cellData -> cellData.getValue().description);
        productDescriptionSwedishColumn.setCellValueFactory(
            cellData -> cellData.getValue().descriptionSwedish);
        productPriceColumn.setCellValueFactory(cellData -> cellData.getValue().price.asObject());
        productStockColumn.setCellValueFactory(cellData -> cellData.getValue().stock.asObject());
        productDietColumn.setCellValueFactory(cellData -> cellData.getValue().dietRestriction);
        productImageColumn.setCellValueFactory(cellData -> cellData.getValue().hasImage);

        productTable.setItems(filteredProducts);
    }

    private void setupProductComboBox() {
        ObservableList<String> productTypes = FXCollections.observableArrayList(
            "burger", "bread", "burger_meat", "drink", "fries", "sauce", "vegetable",
            "nugget", "dessert"
        );
        productTypeComboBox.setItems(productTypes);
        productTypeComboBox.getSelectionModel().select(0);
        currentTableName = "burger";

        productTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    currentTableName = newValue;
                    loadProducts(currentTableName);
                }
            }
        );
    }

    private void loadProducts(String tableName) {
        try {
            List<Map<String, Object>> productsData = databaseDAO.getTableData(tableName);
            List<ProductItem> items = new ArrayList<>();

            for (Map<String, Object> row : productsData) {
                int id = (int) row.get(tableName + "_id");
                String name = (String) row.get(tableName + "_name");
                String nameSwedish = (String) row.get(tableName + "_name_swedish");
                String description = (String) row.get(tableName + "_description");
                String descriptionSwedish = (String) row.get(tableName + "_description_swedish");
                int price = ((Number) row.get(tableName + "_price")).intValue();
                int stock = ((Number) row.get(tableName + "_stock")).intValue();
                String dietRestriction = (String) row.get(tableName + "_diet_restriction");

                // Use a different variable name
                String productSize = "";
                Object sizeObj = row.get(tableName + "_size");
                if (sizeObj != null) {
                    productSize = (String) sizeObj;
                }

                boolean hasImage = getClass().getResource("/images/" +
                    name.toLowerCase().replace(" ", "-") + ".png") != null;

                items.add(new ProductItem(
                    tableName, id, name, nameSwedish, description,
                    descriptionSwedish, price, stock, dietRestriction, productSize, hasImage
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
    private void handleProductSearch() {
        String searchTerm = productSearchField.getText().trim().toLowerCase();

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
    private void handleCreateProduct(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddProduct.fxml"));
            Parent root = loader.load();

            Stage addStage = new Stage();
            addStage.setTitle("Add Product");
            addStage.setScene(new Scene(root));
            addStage.initModality(Modality.APPLICATION_MODAL);
            addStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            addStage.setOnHidden(e -> loadProducts(currentTableName));
            addStage.show();

        } catch (IOException e) {
            showAlert("FXML Error",
                "Could not open add product view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleProductEdit() {
        ProductItem selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert("Selection Error", "No Product Selected",
                "Please select a product to edit.", Alert.AlertType.WARNING);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ProductEdit.fxml"));
            Parent root = loader.load();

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
            stage.initOwner(productTable.getScene().getWindow());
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

        // Simple confirmation dialog - no separate FXML needed
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Product");
        confirmAlert.setContentText(
            "Are you sure you want to delete \"" + selectedProduct.getName() + "\" (ID: " +
                selectedProduct.getId() + ")?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Delete directly using DatabaseManager
                    databaseDAO.deleteProduct(
                        selectedProduct.getTableName(),
                        selectedProduct.getTableName() + "_id",
                        selectedProduct.getId()
                    );

                    // Show success message
                    showAlert("Success", "Product Deleted",
                        "Product deleted successfully!", Alert.AlertType.INFORMATION);

                    // Refresh the table
                    refreshTable();

                } catch (SQLException e) {
                    showAlert("Error", "Delete Failed",
                        "Failed to delete product: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    // =========================== UTILITY METHODS ===========================
    @Override
    public void refreshTable() {
        loadAllMeals();
        loadProducts(currentTableName);
    }

    public void refreshProductTable() {
        loadProducts(currentTableName);
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // =========================== DATA CLASSES ===========================
    // MealData class (keep your existing one)
    public static class MealData {
        private final SimpleStringProperty mealId;
        private final SimpleStringProperty mealName;
        private final SimpleStringProperty mealNameSwedish;
        private final SimpleStringProperty mealDescription;
        private final SimpleStringProperty mealDescriptionSwedish;
        private final SimpleStringProperty mealPrice;
        private final SimpleStringProperty mealStock;
        private final SimpleStringProperty mealDietRestriction;
        private final boolean kidsSizeMeal;
        private final int actualMealId;
        private final int actualMealPrice;
        private final int actualMealStock;

        public MealData(Integer mealId, String mealName, String mealNameSwedish,
                        String mealDescription, String mealDescriptionSwedish,
                        Integer mealPrice, Integer mealStock, String mealDietRestriction,
                        boolean kidsSizeMeal) {
            this.actualMealId = mealId;
            this.actualMealPrice = mealPrice;
            this.actualMealStock = mealStock;
            this.mealId = new SimpleStringProperty(String.valueOf(mealId));
            this.mealName = new SimpleStringProperty(mealName != null ? mealName : "");
            this.mealNameSwedish =
                new SimpleStringProperty(mealNameSwedish != null ? mealNameSwedish : "");
            this.mealDescription =
                new SimpleStringProperty(mealDescription != null ? mealDescription : "");
            this.mealDescriptionSwedish = new SimpleStringProperty(
                mealDescriptionSwedish != null ? mealDescriptionSwedish : "");
            this.mealPrice = new SimpleStringProperty(String.format("%d", mealPrice));
            this.mealStock = new SimpleStringProperty(String.valueOf(mealStock));
            this.mealDietRestriction =
                new SimpleStringProperty(mealDietRestriction != null ? mealDietRestriction : "");
            this.kidsSizeMeal = kidsSizeMeal;
        }

        public String getMealId() {
            return mealId.get();
        }

        public String getMealName() {
            return mealName.get();
        }

        public String getMealNameSwedish() {
            return mealNameSwedish.get();
        }

        public String getMealDescription() {
            return mealDescription.get();
        }

        public String getMealDescriptionSwedish() {
            return mealDescriptionSwedish.get();
        }

        public String getMealPrice() {
            return mealPrice.get();
        }

        public String getMealStock() {
            return mealStock.get();
        }

        public String getMealDietRestriction() {
            return mealDietRestriction.get();
        }

        public boolean isKidsSizeMeal() {
            return kidsSizeMeal;
        }

        public int getActualMealId() {
            return actualMealId;
        }

        public int getActualMealPrice() {
            return actualMealPrice;
        }

        public int getActualMealStock() {
            return actualMealStock;
        }
    }

    // ProductItem class
    public static class ProductItem {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty nameSwedish;
        private final SimpleStringProperty description;
        private final SimpleStringProperty descriptionSwedish;
        private final SimpleIntegerProperty price;
        private final SimpleIntegerProperty stock;
        private final SimpleStringProperty dietRestriction;
        private final SimpleStringProperty size;
        private final SimpleStringProperty hasImage;
        private final String tableName;

        // Updated constructor with correct parameter order
        public ProductItem(String tableName, int id, String name, String nameSwedish,
                           String description, String descriptionSwedish,
                           int price, int stock, String dietRestriction, String size,
                           boolean hasImage) {
            this.tableName = tableName;
            this.id = new SimpleIntegerProperty(id);
            this.name = new SimpleStringProperty(name != null ? name : "");
            this.nameSwedish = new SimpleStringProperty(nameSwedish != null ? nameSwedish : "");
            this.description = new SimpleStringProperty(description != null ? description : "");
            this.descriptionSwedish =
                new SimpleStringProperty(descriptionSwedish != null ? descriptionSwedish : "");
            this.price = new SimpleIntegerProperty(price);
            this.stock = new SimpleIntegerProperty(stock);
            this.dietRestriction =
                new SimpleStringProperty(dietRestriction != null ? dietRestriction : "");
            this.size = new SimpleStringProperty(size != null ? size : "");
            this.hasImage = new SimpleStringProperty(hasImage ? "Yes" : "No");
        }

        // Getters
        public int getId() {
            return id.get();
        }

        public String getName() {
            return name.get();
        }

        public String getNameSwedish() {
            return nameSwedish.get();
        }

        public String getDescription() {
            return description.get();
        }

        public String getDescriptionSwedish() {
            return descriptionSwedish.get();
        }

        public int getPrice() {
            return price.get();
        }

        public int getStock() {
            return stock.get();
        }

        public String getDietRestriction() {
            return dietRestriction.get();
        }

        public String getSize() {
            return size.get();
        }

        public String getTableName() {
            return tableName;
        }

        public String getHasImage() {
            return hasImage.get();
        }
    }

}