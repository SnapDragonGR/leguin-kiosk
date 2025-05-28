package org.example.Product;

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
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Product.DatabaseDAO_1;
import org.example.Product.DeleteConfirmationMealController;
import org.example.Product.EditMealController;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class MealSearchController implements Initializable {

  @FXML private ComboBox<String> productTypeComboBox;
  @FXML private TextField searchField;
  @FXML private TableView<MealData> productTable;
  @FXML private TableColumn<MealData, String> idColumn;
  @FXML private TableColumn<MealData, String> nameColumn;
  @FXML private TableColumn<MealData, String> nameSwedishColumn;
  @FXML private TableColumn<MealData, String> descriptionColumn;
  @FXML private TableColumn<MealData, String> descriptionSwedishColumn;
  @FXML private TableColumn<MealData, String> priceColumn;
  @FXML private TableColumn<MealData, String> stockColumn;
  @FXML private TableColumn<MealData, String> dietColumn;
  @FXML private Button deleteButton;
  @FXML private Button editButton;
@FXML private Button createButton;
  private DatabaseDAO_1 databaseDAO;
  private ObservableList<MealData> mealList;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    databaseDAO = new DatabaseDAO_1();
    mealList = FXCollections.observableArrayList();

    setupTableColumns();
    setupComboBox();
    loadAllMeals();

    // Enable/disable buttons based on selection
    productTable.getSelectionModel().selectedItemProperty().addListener(
        (obs, oldSelection, newSelection) -> {
          boolean hasSelection = newSelection != null;
          deleteButton.setDisable(!hasSelection);
          editButton.setDisable(!hasSelection);
        }
    );

    // Initially disable buttons
    deleteButton.setDisable(true);
    editButton.setDisable(true);
  }

  private void setupTableColumns() {
    idColumn.setCellValueFactory(new PropertyValueFactory<>("mealId"));
    nameColumn.setCellValueFactory(new PropertyValueFactory<>("mealName"));
    nameSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("mealNameSwedish"));
    descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("mealDescription"));
    descriptionSwedishColumn.setCellValueFactory(new PropertyValueFactory<>("mealDescriptionSwedish"));
    priceColumn.setCellValueFactory(new PropertyValueFactory<>("mealPrice"));
    stockColumn.setCellValueFactory(new PropertyValueFactory<>("mealStock"));
    dietColumn.setCellValueFactory(new PropertyValueFactory<>("mealDietRestriction"));

    productTable.setItems(mealList);
  }

  private void setupComboBox() {
    ObservableList<String> categories = FXCollections.observableArrayList(
        "All Meals",
        "Kids Size",
        "Regular Size",
        "Vegetarian",
        "Vegan",
        "Gluten-Free"
    );
    productTypeComboBox.setItems(categories);
    productTypeComboBox.setValue("All Meals");
  }

  private void loadAllMeals() {
    try {
      List<Map<String, Object>> meals = databaseDAO.getTableData("meal");
      mealList.clear();

      for (Map<String, Object> meal : meals) {
        // Safe casting for numeric values
        int mealId = ((Number) meal.get("meal_id")).intValue();
        double mealPrice = ((Number) meal.get("meal_price")).doubleValue();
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
      showError("Error loading meals", "Failed to load meals from database: " + e.getMessage());
    } catch (ClassCastException e) {
      showError("Data Type Error", "Error processing meal data: " + e.getMessage());
      e.printStackTrace();
    }
  }

  @FXML
  private void handleSearch() {
    String searchText = searchField.getText().toLowerCase().trim();
    String selectedCategory = productTypeComboBox.getValue();

    try {
      List<Map<String, Object>> allMeals = databaseDAO.getTableData("meal");
      mealList.clear();

      for (Map<String, Object> meal : allMeals) {
        String mealName = ((String) meal.get("meal_name")).toLowerCase();
        String mealNameSwedish = meal.get("meal_name_swedish") != null ?
            ((String) meal.get("meal_name_swedish")).toLowerCase() : "";
        String dietRestriction = (String) meal.get("meal_diet_restriction");

        // Safe casting for numeric values
        int kidsSizeValue = ((Number) meal.get("kids_size_meal")).intValue();
        boolean isKidsSize = kidsSizeValue == 1;

        // Check search text match
        boolean matchesSearch = searchText.isEmpty() ||
            mealName.contains(searchText) ||
            mealNameSwedish.contains(searchText);

        // Check category filter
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
              matchesCategory = dietRestriction != null &&
                  dietRestriction.toLowerCase().contains("vegetarian");
              break;
            case "Vegan":
              matchesCategory = dietRestriction != null &&
                  dietRestriction.toLowerCase().contains("vegan");
              break;
            case "Gluten-Free":
              matchesCategory = dietRestriction != null &&
                  dietRestriction.toLowerCase().contains("gluten-free");
              break;
          }
        }

        if (matchesSearch && matchesCategory) {
          // Safe casting for all numeric values
          int mealId = ((Number) meal.get("meal_id")).intValue();
          double mealPrice = ((Number) meal.get("meal_price")).doubleValue();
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
  private void handleEdit() {
    MealData selectedMeal = productTable.getSelectionModel().getSelectedItem();
    if (selectedMeal == null) {
      showWarning("No Selection", "Please select a meal to edit.");
      return;
    }

    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/EditMeal.fxml"));
      Parent root = loader.load();

      EditMealController editController = loader.getController();
      editController.setMealData(selectedMeal);
      editController.setParentController(this);

      Stage editStage = new Stage();
      editStage.setTitle("Edit Meal");
      editStage.setScene(new Scene(root));
      editStage.initModality(Modality.WINDOW_MODAL);
      editStage.initOwner(productTable.getScene().getWindow());
      editStage.showAndWait();

    } catch (IOException e) {
      showError("Error", "Failed to open edit window: " + e.getMessage());
    }
  }

  @FXML
  private void handleDelete() {
    MealData selectedMeal = productTable.getSelectionModel().getSelectedItem();
    if (selectedMeal == null) {
      showWarning("No Selection", "Please select a meal to delete.");
      return;
    }

    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/DeleteConfirmationMeal.fxml"));
      Parent root = loader.load();

      org.example.Product.DeleteConfirmationMealController deleteController = loader.getController();
      deleteController.setMealData(selectedMeal);
      deleteController.setParentController(this);

      Stage deleteStage = new Stage();
      deleteStage.setTitle("Confirm Delete");
      deleteStage.setScene(new Scene(root));
      deleteStage.initModality(Modality.WINDOW_MODAL);
      deleteStage.initOwner(productTable.getScene().getWindow());
      deleteStage.showAndWait();

    } catch (IOException e) {
      showError("Error", "Failed to open delete confirmation: " + e.getMessage());
    }
  }

  @FXML
  private void handleCancel() {
    Stage stage = (Stage) productTable.getScene().getWindow();
    stage.close();
  }

  public void refreshTable() {
    loadAllMeals();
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

  // Inner class for meal data representation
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
    private final double actualMealPrice;
    private final int actualMealStock;

    public MealData(Integer mealId, String mealName, String mealNameSwedish,
                    String mealDescription, String mealDescriptionSwedish,
                    Double mealPrice, Integer mealStock, String mealDietRestriction,
                    boolean kidsSizeMeal) {
      this.actualMealId = mealId;
      this.actualMealPrice = mealPrice;
      this.actualMealStock = mealStock;
      this.mealId = new SimpleStringProperty(String.valueOf(mealId));
      this.mealName = new SimpleStringProperty(mealName != null ? mealName : "");
      this.mealNameSwedish = new SimpleStringProperty(mealNameSwedish != null ? mealNameSwedish : "");
      this.mealDescription = new SimpleStringProperty(mealDescription != null ? mealDescription : "");
      this.mealDescriptionSwedish = new SimpleStringProperty(mealDescriptionSwedish != null ? mealDescriptionSwedish : "");
      this.mealPrice = new SimpleStringProperty(String.format("%.2f", mealPrice));
      this.mealStock = new SimpleStringProperty(String.valueOf(mealStock));
      this.mealDietRestriction = new SimpleStringProperty(mealDietRestriction != null ? mealDietRestriction : "");
      this.kidsSizeMeal = kidsSizeMeal;
    }

    // Getters for TableView
    public String getMealId() { return mealId.get(); }
    public String getMealName() { return mealName.get(); }
    public String getMealNameSwedish() { return mealNameSwedish.get(); }
    public String getMealDescription() { return mealDescription.get(); }
    public String getMealDescriptionSwedish() { return mealDescriptionSwedish.get(); }
    public String getMealPrice() { return mealPrice.get(); }
    public String getMealStock() { return mealStock.get(); }
    public String getMealDietRestriction() { return mealDietRestriction.get(); }
    public boolean isKidsSizeMeal() { return kidsSizeMeal; }

    // Getters for actual values
    public int getActualMealId() { return actualMealId; }
    public double getActualMealPrice() { return actualMealPrice; }
    public int getActualMealStock() { return actualMealStock; }
  }

  public void handleCreate(ActionEvent event){
  try{
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/mealAdd.fxml"));
    Parent root = loader.load();

    // Create and configure the new stage
    Stage mealStage = new Stage();
    mealStage.setTitle("Create New Meal");
    mealStage.setScene(new Scene(root));

    // Set modality to block interaction with other windows
    mealStage.initModality(Modality.APPLICATION_MODAL);
    mealStage.initOwner(((Node)event.getSource()).getScene().getWindow());

    // Show the window
    mealStage.showAndWait();

  } catch (IOException e) {
    showError("FXML Error",
            "Could not open meal creation view");
    e.printStackTrace();
  }
}
}