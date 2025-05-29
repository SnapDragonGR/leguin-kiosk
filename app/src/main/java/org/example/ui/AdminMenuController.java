package org.example.ui;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import org.example.*;

public class AdminMenuController implements Initializable {
    @FXML private Label headerLabel;
    @FXML private Button viewButton;
    @FXML private Button editButton;
    @FXML private Button addButton;
    @FXML private Button createMeal;
    @FXML private Button editMeal;
    private DatabaseManager databaseDAO;

    @FXML private Tab productsTab;
    @FXML private Tab mealsTab;
    @FXML private AnchorPane productsContent;
    @FXML private AnchorPane mealsContent;


    @Override
    public void initialize(URL url, ResourceBundle rb) {
        databaseDAO = new DatabaseManager();
    }

    @FXML
    private void handleViewButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ViewProduct.fxml"));
            Parent root = loader.load();

            // Create a new stage for the view product window
            Stage stage = new Stage();
            stage.setTitle("View Products");
            stage.setScene(new Scene(root));

            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());

            // Show the window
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
            addStage.setTitle("Add Product");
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
            searchStage.setTitle("Search Products");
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
            showAlert("FXML Error",
                "Could not open meal creation view",
                "Error: " + e.getMessage(),
                Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    private void loadProductsTab() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/product_search.fxml"));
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
            stage.setTitle("Edit Meal");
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
}