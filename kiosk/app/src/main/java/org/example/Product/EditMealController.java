package org.example.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.Product.DatabaseDAO_1;
import org.example.category.mealsCRUD;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class EditMealController {

  @FXML private TextField idField;
  @FXML private TextField nameField;
  @FXML private TextField nameSwedishField;
  @FXML private TextArea descField;
  @FXML private TextArea descSwedishField;
  @FXML private TextField priceField;
  @FXML private TextField stockField;
  @FXML private TextField dietField;
  @FXML private CheckBox kidsSizeCheckBox;

  // Product Tables - Products in meal
  @FXML private TableView<MealProduct> burgerTable;
  @FXML private TableView<MealProduct> drinkTable;
  @FXML private TableView<MealProduct> friesTable;
  @FXML private TableView<MealProduct> sauceTable;
  @FXML private TableView<MealProduct> nuggetTable;
  @FXML private TableView<MealProduct> dessertTable;

  // Available Product Tables
  @FXML private TableView<AvailableProduct> availableBurgerTable;
  @FXML private TableView<AvailableProduct> availableDrinkTable;
  @FXML private TableView<AvailableProduct> availableFriesTable;
  @FXML private TableView<AvailableProduct> availableSauceTable;
  @FXML private TableView<AvailableProduct> availableNuggetTable;
  @FXML private TableView<AvailableProduct> availableDessertTable;

  // Buttons for each product type
  @FXML private Button addBurgerBtn, updateBurgerBtn, removeBurgerBtn;
  @FXML private Button addDrinkBtn, updateDrinkBtn, removeDrinkBtn;
  @FXML private Button addFriesBtn, updateFriesBtn, removeFriesBtn;
  @FXML private Button addSauceBtn, updateSauceBtn, removeSauceBtn;
  @FXML private Button addNuggetBtn, updateNuggetBtn, removeNuggetBtn;
  @FXML private Button addDessertBtn, updateDessertBtn, removeDessertBtn;

  private DatabaseDAO_1 databaseDAO;
  private MealSearchController.MealData mealData;
  private MealSearchController parentController;

  // Observable lists for each product type
  private ObservableList<MealProduct> burgerProducts = FXCollections.observableArrayList();
  private ObservableList<MealProduct> drinkProducts = FXCollections.observableArrayList();
  private ObservableList<MealProduct> friesProducts = FXCollections.observableArrayList();
  private ObservableList<MealProduct> sauceProducts = FXCollections.observableArrayList();
  private ObservableList<MealProduct> nuggetProducts = FXCollections.observableArrayList();
  private ObservableList<MealProduct> dessertProducts = FXCollections.observableArrayList();

  private ObservableList<AvailableProduct> availableBurgers = FXCollections.observableArrayList();
  private ObservableList<AvailableProduct> availableDrinks = FXCollections.observableArrayList();
  private ObservableList<AvailableProduct> availableFries = FXCollections.observableArrayList();
  private ObservableList<AvailableProduct> availableSauces = FXCollections.observableArrayList();
  private ObservableList<AvailableProduct> availableNuggets = FXCollections.observableArrayList();
  private ObservableList<AvailableProduct> availableDesserts = FXCollections.observableArrayList();

  public void initialize() {
    databaseDAO = new DatabaseDAO_1();
    setupProductTables();
    setupButtonStates();
  }

  public void setMealData(MealSearchController.MealData mealData) {
    this.mealData = mealData;
    populateFields();
    loadMealProducts();
    loadAvailableProducts();
  }

  public void setParentController(MealSearchController parentController) {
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
    setupButtonStateForProductType(burgerTable, availableBurgerTable, updateBurgerBtn, removeBurgerBtn, addBurgerBtn);
    setupButtonStateForProductType(drinkTable, availableDrinkTable, updateDrinkBtn, removeDrinkBtn, addDrinkBtn);
    setupButtonStateForProductType(friesTable, availableFriesTable, updateFriesBtn, removeFriesBtn, addFriesBtn);
    setupButtonStateForProductType(sauceTable, availableSauceTable, updateSauceBtn, removeSauceBtn, addSauceBtn);
    setupButtonStateForProductType(nuggetTable, availableNuggetTable, updateNuggetBtn, removeNuggetBtn, addNuggetBtn);
    setupButtonStateForProductType(dessertTable, availableDessertTable, updateDessertBtn, removeDessertBtn, addDessertBtn);
  }

  private void setupButtonStateForProductType(TableView<MealProduct> mealTable,
                                              TableView<AvailableProduct> availableTable,
                                              Button updateBtn, Button removeBtn, Button addBtn) {
    // Initially disable update and remove buttons
    updateBtn.setDisable(true);
    removeBtn.setDisable(true);
    addBtn.setDisable(true);

    // Enable/disable based on meal table selection
    mealTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
      boolean hasSelection = newSelection != null;
      updateBtn.setDisable(!hasSelection);
      removeBtn.setDisable(!hasSelection);
    });

    // Enable/disable add button based on available table selection
    availableTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
      addBtn.setDisable(newSelection == null);
    });
  }

  private void setupMealProductTable(TableView<MealProduct> table) {
    TableColumn<MealProduct, String> nameCol = new TableColumn<>("Name");
    nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
    nameCol.setPrefWidth(150);

    TableColumn<MealProduct, Integer> countCol = new TableColumn<>("Count");
    countCol.setCellValueFactory(new PropertyValueFactory<>("count"));
    countCol.setPrefWidth(80);

    TableColumn<MealProduct, Double> priceCol = new TableColumn<>("Price");
    priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
    priceCol.setPrefWidth(80);

    table.getColumns().clear();
    table.getColumns().addAll(nameCol, countCol, priceCol);
  }

  private void setupAvailableProductTable(TableView<AvailableProduct> table) {
    TableColumn<AvailableProduct, String> nameCol = new TableColumn<>("Name");
    nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
    nameCol.setPrefWidth(150);

    TableColumn<AvailableProduct, Double> priceCol = new TableColumn<>("Price");
    priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
    priceCol.setPrefWidth(80);

    TableColumn<AvailableProduct, Integer> stockCol = new TableColumn<>("Stock");
    stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
    stockCol.setPrefWidth(80);

    table.getColumns().clear();
    table.getColumns().addAll(nameCol, priceCol, stockCol);
  }

  // Utility methods for type conversion
  private int convertToInt(Object value) {
    if (value == null) {
      return 0;
    }

    if (value instanceof Integer) {
      return (Integer) value;
    } else if (value instanceof Long) {
      return ((Long) value).intValue();
    } else if (value instanceof Number) {
      return ((Number) value).intValue();
    } else {
      try {
        return Integer.parseInt(value.toString());
      } catch (NumberFormatException e) {
        System.err.println("Could not convert value to int: " + value);
        return 0;
      }
    }
  }

  private double convertToDouble(Object value) {
    if (value == null) {
      return 0.0;
    }

    if (value instanceof BigDecimal) {
      return ((BigDecimal) value).doubleValue();
    } else if (value instanceof Double) {
      return (Double) value;
    } else if (value instanceof Float) {
      return ((Float) value).doubleValue();
    } else if (value instanceof Long) {
      return ((Long) value).doubleValue();
    } else if (value instanceof Integer) {
      return ((Integer) value).doubleValue();
    } else if (value instanceof Number) {
      return ((Number) value).doubleValue();
    } else {
      try {
        return Double.parseDouble(value.toString());
      } catch (NumberFormatException e) {
        System.err.println("Could not convert value to double: " + value);
        return 0.0;
      }
    }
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
          String tableName = "meal_" + productType;
          boolean success = mealsCRUD.addProductMeal(tableName, productType,
              mealData.getActualMealId(), product.getId(), quantity);

          if (success) {
            showInfo("Success", "Product added to meal successfully!");
            loadMealProducts(); // Refresh the meal products display
          } else {
            showError("Error", "Failed to add product to meal.");
          }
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
            String tableName = "meal_" + productType;
            boolean success = mealsCRUD.addProductMeal(tableName, productType,
                mealData.getActualMealId(), mealProduct.getId(), newQuantity);

            if (success) {
              showInfo("Success", "Product count updated successfully!");
              loadMealProducts(); // Refresh the meal products display
            } else {
              showError("Error", "Failed to update product count.");
            }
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
          String tableName = "meal_" + productType;
          String productIdColumn = productType + "_id";

          removeProductFromMealDatabase(tableName, mealData.getActualMealId(), mealProduct.getId(), productIdColumn);

          showInfo("Success", "Product removed from meal successfully!");
          loadMealProducts(); // Refresh the meal products display

        } catch (Exception e) {
          showError("Error", "Failed to remove product from meal: " + e.getMessage());
        }
      }
    });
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
      String tableName = "meal_" + productType;
      List<Map<String, Object>> mealProducts = databaseDAO.getTableData(tableName);

      productList.clear();
      for (Map<String, Object> row : mealProducts) {
        int rowMealId = convertToInt(row.get("meal_id"));
        if (rowMealId == mealId) {
          int productId = convertToInt(row.get(productType + "_id"));
          int count = convertToInt(row.get("meal_" + productType + "_count"));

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
      e.printStackTrace();
    } catch (Exception e) {
      System.err.println("Unexpected error loading meal products: " + e.getMessage());
      e.printStackTrace();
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
      e.printStackTrace();
    } catch (Exception e) {
      System.err.println("Unexpected error loading available products: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void removeProductFromMealDatabase(String tableName, int mealId, int productId, String productIdColumn) throws SQLException {
    String sql = "DELETE FROM " + tableName + " WHERE meal_id = ? AND " + productIdColumn + " = ?";

    try (var conn = org.example.DBConnection_1.getConnection();
         var ps = conn.prepareStatement(sql)) {

      ps.setInt(1, mealId);
      ps.setInt(2, productId);

      int rowsAffected = ps.executeUpdate();
      if (rowsAffected == 0) {
        throw new SQLException("No product relationship found to delete.");
      }
    }
  }

  @FXML
  private void onUpdateClicked() {
    if (!validateFields()) {
      return;
    }

    try {
      databaseDAO.updateMeal(
          mealData.getActualMealId(),
          nameField.getText().trim(),
          nameSwedishField.getText().trim(),
          descField.getText().trim(),
          descSwedishField.getText().trim(),
          Double.parseDouble(priceField.getText().trim()),
          Integer.parseInt(stockField.getText().trim()),
          dietField.getText().trim(),
          null,
          kidsSizeCheckBox.isSelected()
      );

      showInfo("Success", "Meal updated successfully.");

      if (parentController != null) {
        parentController.refreshTable();
      }

      onCancelClicked();

    } catch (SQLException e) {
      showError("Update Error", "Failed to update meal: " + e.getMessage());
    } catch (NumberFormatException e) {
      showError("Invalid Input", "Please check price and stock values.");
    }
  }

  private boolean validateFields() {
    if (nameField.getText().trim().isEmpty()) {
      showError("Validation Error", "Meal name is required.");
      return false;
    }

    try {
      double price = Double.parseDouble(priceField.getText().trim());
      if (price < 0) {
        showError("Validation Error", "Price must be positive.");
        return false;
      }
    } catch (NumberFormatException e) {
      showError("Validation Error", "Please enter a valid price.");
      return false;
    }

    try {
      int stock = Integer.parseInt(stockField.getText().trim());
      if (stock < 0) {
        showError("Validation Error", "Stock must be positive.");
        return false;
      }
    } catch (NumberFormatException e) {
      showError("Validation Error", "Please enter a valid stock number.");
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

  // Inner classes for table data
  public static class MealProduct {
    private int id;
    private String name;
    private int count;
    private double price;

    public MealProduct(int id, String name, int count, double price) {
      this.id = id;
      this.name = name;
      this.count = count;
      this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCount() { return count; }
    public double getPrice() { return price; }
    public void setCount(int count) { this.count = count; }
  }

  public static class AvailableProduct {
    private int id;
    private String name;
    private double price;
    private int stock;

    public AvailableProduct(int id, String name, double price, int stock) {
      this.id = id;
      this.name = name;
      this.price = price;
      this.stock = stock;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
  }
}