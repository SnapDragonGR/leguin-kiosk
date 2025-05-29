package org.example.ui;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;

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
import static org.example.Babel.$;

public class AdminMenuController implements Initializable, RefreshableController {
    @FXML private Label categoryTypeLabel, headerLabel, headerLabel1,
		titleLabel;
	@FXML private Tab mealsTab, productsTab;
	@FXML private AnchorPane mealsContent, productsContent;
	@FXML private ComboBox<String> productTypeComboBox;
    @FXML private Button addButton, backButton, createMeal, createMealButton,
		deleteButton, editButton, editButton1, editMeal, searchButton, viewButton;
    @FXML private TextField searchField;
    @FXML private TableView<MealSearchController.MealData> productTable;
    @FXML private TableColumn<MealSearchController.MealData, String>
		descriptionColumn, descriptionSwedishColumn, dietColumn, idColumn,
		nameColumn, nameSwedishColumn, priceColumn, stockColumn;

	private DatabaseManager databaseDAO;
    private ObservableList<MealSearchController.MealData> mealList;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        databaseDAO = new DatabaseManager();
        mealList = FXCollections.observableArrayList();

		setupTranslations();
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
        editButton.setDisable(false);
    }

	private void setupTranslations() {
		titleLabel.setText($("LeGuin Admin Panel"));
		headerLabel.setText($("Product Management"));
		headerLabel1.setText($("Meal Management"));
		productsTab.setText($("Products"));
		mealsTab.setText($("Meals"));
		categoryTypeLabel.setText($("Category Type:"));
		addButton.setText($("Add Product"));
		editButton.setText($("Edit Product"));
		viewButton.setText($("View Product"));
		searchButton.setText($("Search"));
		searchField.setPromptText($("Enter meal name to search"));
		createMealButton.setText($("Create"));
		idColumn.setText($("ID"));
		nameColumn.setText($("Name"));
		nameSwedishColumn.setText($("Name (Swedish)"));
		descriptionColumn.setText($("Description"));
		descriptionSwedishColumn.setText($("Description (Swedish)"));
		priceColumn.setText($("Price"));
		stockColumn.setText($("Stock"));
		dietColumn.setText($("Diet Restriction"));
		deleteButton.setText($("Delete"));
		editButton1.setText($("Edit"));
	}

    @FXML
    private void handleViewButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ViewProduct.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle($("View Products"));
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());
            stage.showAndWait();
        } catch (IOException e) {
            showAlert("Database Error",
                "Could not retrieve products",
                e.getMessage(),
                Alert.AlertType.ERROR);
        }
    }
    @FXML
    private void handleAddButton(ActionEvent event) {
        try {
            URL fxmlLocation = getClass().getResource("/fxml/AddProduct.fxml");
            if (fxmlLocation == null)
                throw new IOException("FXML file not found at: /fxml/AddProduct.fxml");

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Stage addStage = new Stage();
            addStage.setTitle($("Add Product"));
            addStage.setScene(new Scene(root));
            addStage.initModality(Modality.APPLICATION_MODAL);
            addStage.initOwner(((Node)event.getSource()).getScene().getWindow());
            addStage.show();
        } catch (IOException e) {
            showAlert("FXML Error",
                "Could not open add product view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    // Universal alert method
    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleEditButton(ActionEvent event) {
        try {
            // Changed to open search window instead of direct edit
            URL fxmlLocation = getClass().getResource("/fxml/ProductSearch.fxml");
            if (fxmlLocation == null)
                throw new IOException("FXML file not found at: /fxml/ProductSearch.fxml");

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Stage searchStage = new Stage();
            searchStage.setTitle($("Search Products"));
            searchStage.setScene(new Scene(root));
            searchStage.initModality(Modality.APPLICATION_MODAL);
            searchStage.initOwner(((Node)event.getSource()).getScene().getWindow());
            searchStage.show();
        } catch (IOException e) {
            showAlert("FXML Error",
                "Could not open search view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCreateMeal(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MealAdd.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle($("Create New Meal"));
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(((Node)event.getSource()).getScene().getWindow());
            stage.showAndWait();
        } catch (IOException e) {
            showAlert("FXML Error",
                "Could not open meal creation view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    private void loadProductsTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ProductSearch.fxml"));
            Node productSearchPane = loader.load(); // Changed from AnchorPane to Node

            // Make the loaded content fill the tab
            AnchorPane.setTopAnchor(productSearchPane, 0.0);
            AnchorPane.setBottomAnchor(productSearchPane, 0.0);
            AnchorPane.setLeftAnchor(productSearchPane, 0.0);
            AnchorPane.setRightAnchor(productSearchPane, 0.0);

            productsContent.getChildren().clear();
            productsContent.getChildren().add(productSearchPane);
        } catch (IOException e) {
            System.err.println("Error loading Products tab: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEditMealPopup(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MealSearch.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle($("Edit Meal"));
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(((Node)event.getSource()).getScene().getWindow());
            stage.showAndWait();
        } catch (IOException e) {
            showAlert("FXML Error",
                "Could not open Edit Meal view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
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
            $("All Meals"),
			$("Kids Size"),
			$("Regular Size"),
			$("Vegetarian"),
			$("Vegan"),
			$("Gluten-Free")
        );
        productTypeComboBox.setItems(categories);
        productTypeComboBox.setValue($("All Meals"));
    }

    private void loadAllMeals() {
        try {
            List<Map<String, Object>> meals = databaseDAO.getTableData("meal");
            mealList.clear();

            for (Map<String, Object> meal : meals) {
                // Safe casting for numeric values
                int mealId = ((Number) meal.get("meal_id")).intValue();
                int mealPrice = ((Number) meal.get("meal_price")).intValue();
                int mealStock = ((Number) meal.get("meal_stock")).intValue();
                int kidsSizeValue = ((Number) meal.get("kids_size_meal")).intValue();

                MealSearchController.MealData mealData = new MealSearchController.MealData(
                    mealId,
                    (String)meal.get("meal_name"),
                    (String)meal.get("meal_name_swedish"),
                    (String)meal.get("meal_description"),
                    (String)meal.get("meal_description_swedish"),
                    mealPrice,
                    mealStock,
                    (String)meal.get("meal_diet_restriction"),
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
                String mealName = ((String)meal.get("meal_name")).toLowerCase();
                String mealNameSwedish = meal.get("meal_name_swedish") != null ?
                    ((String) meal.get("meal_name_swedish")).toLowerCase() : "";
                String dietRestriction = (String)meal.get("meal_diet_restriction");

                // Safe casting for numeric values
                int kidsSizeValue = ((Number)meal.get("kids_size_meal")).intValue();
                boolean isKidsSize = kidsSizeValue == 1;

                // Check search text match
                boolean matchesSearch =
					searchText.isEmpty()
					|| mealName.contains(searchText)
					|| mealNameSwedish.contains(searchText);

                // Check category filter
                boolean matchesCategory = true;
                if (!$("All Meals").equals(selectedCategory)) {
                    if (selectedCategory.equals($("Kids Size"))) {
						matchesCategory = isKidsSize;
					} else if (selectedCategory.equals($("Regular Size"))) {
						matchesCategory = !isKidsSize;
					} else if (selectedCategory.equals($("Vegetarian"))) {
						matchesCategory =
						  dietRestriction != null
						  && dietRestriction.toLowerCase().contains(
							  $("Vegetarian").toLowerCase());
					} else if (selectedCategory.equals($("Vegan"))) {
						matchesCategory =
						  dietRestriction != null
						  && dietRestriction.toLowerCase().contains(
							  $("Vegan").toLowerCase());
					} else if (selectedCategory.equals($("Gluten-Free"))) {
						matchesCategory =
						  dietRestriction != null
						  && dietRestriction.toLowerCase().contains(
							  $("Gluten-Free").toLowerCase());
                    }
                }

                if (matchesSearch && matchesCategory) {
                    // Safe casting for all numeric values
                    int mealId = ((Number) meal.get("meal_id")).intValue();
                    int mealPrice = ((Number) meal.get("meal_price")).intValue();
                    int mealStock = ((Number) meal.get("meal_stock")).intValue();

                    MealSearchController.MealData mealData = new MealSearchController.MealData(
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
        MealSearchController.MealData selectedMeal = productTable.getSelectionModel().getSelectedItem();
        if (selectedMeal == null) {
            showWarning($("No Selection"), $("Please select a meal to edit."));
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/EditMeal.fxml"));
            Parent root = loader.load();

            EditMealController editController = loader.getController();
            editController.setMealData(selectedMeal);
            editController.setParentController(this);

            Stage editStage = new Stage();
            editStage.setTitle($("Edit Meal"));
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
        MealSearchController.MealData selectedMeal = productTable.getSelectionModel().getSelectedItem();
        if (selectedMeal == null) {
            showWarning($("No Selection"), $("Please select a meal to delete."));
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DeleteMealConfirmation.fxml"));
            Parent root = loader.load();

            DeleteConfirmationMealController deleteController = loader.getController();
            deleteController.setMealData(selectedMeal);
            deleteController.setParentController(this);

            Stage deleteStage = new Stage();
            deleteStage.setTitle($("Confirm Delete"));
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

    @Override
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
            this.mealNameSwedish = new SimpleStringProperty(mealNameSwedish != null ? mealNameSwedish : "");
            this.mealDescription = new SimpleStringProperty(mealDescription != null ? mealDescription : "");
            this.mealDescriptionSwedish = new SimpleStringProperty(mealDescriptionSwedish != null ? mealDescriptionSwedish : "");
            this.mealPrice = new SimpleStringProperty(String.format("%d", mealPrice));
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
        public int getActualMealPrice() { return actualMealPrice; }
        public int getActualMealStock() { return actualMealStock; }
    }
}