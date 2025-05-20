package org.example;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AddProductController implements Initializable {
    @FXML private TextField nameField;
    @FXML private TextField swNameField;
    @FXML private TextField priceField;
    @FXML private TextField dietField;
    @FXML private TextField stockField;
    @FXML private TextField descField;
    @FXML private TextField sizeField;
    @FXML private TextField swDescField;
    @FXML private ChoiceBox<String> categoryField;

    private final DatabaseDAO_1 dao = new DatabaseDAO_1();

    // Product categories
    private final ObservableList<String> categories = FXCollections.observableArrayList(
            "bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
            "drinks", "fries", "meal", "meal_burger", "meal_drinks", "meal_fries",
            "meal_nugget", "meal_sauce", "meat", "nuggets", "sauce", "vegetable"
    );

    // Diet restriction options
    private final String[] dietOptions = {"None", "Vegetarian", "Vegan", "Gluten-Free", "Lactose-Free"};

    // Size options
    private final String[] sizeOptions = {"Small", "Medium", "Large", "XL", "Standard"};

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Set up the category choice box
        categoryField.setItems(categories);
        categoryField.setValue("burger"); // Default value

        // Set up tooltips for fields
        dietField.setPromptText("e.g., Vegetarian, Vegan, Gluten-Free");
        sizeField.setPromptText("e.g., Small, Medium, Large");
    }

    @FXML
    private void handleAddProduct(ActionEvent event) {
        try {
            // Input validation
            if (isAnyFieldEmpty()) {
                showAlert("Input Error", "All fields are required.", Alert.AlertType.ERROR);
                return;
            }

            // Retrieve the input values from the text fields
            String name = nameField.getText().trim();
            String swName = swNameField.getText().trim();
            String category = categoryField.getValue();

            // Parse numeric values
            double price;
            int stock;

            try {
                price = Double.parseDouble(priceField.getText().trim());
                if (price <= 0) {
                    showAlert("Input Error", "Price must be greater than zero.", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Input Error", "Please enter a valid number for price.", Alert.AlertType.ERROR);
                return;
            }

            try {
                stock = Integer.parseInt(stockField.getText().trim());
                if (stock < 0) {
                    showAlert("Input Error", "Stock cannot be negative.", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Input Error", "Please enter a valid number for stock.", Alert.AlertType.ERROR);
                return;
            }

            String diet = dietField.getText().trim();
            String desc = descField.getText().trim();
            String size = sizeField.getText().trim();
            String swDesc = swDescField.getText().trim();

            // Add the product to the database
            dao.addProduct(category, new Product_1(0, name, swName, price, diet, stock, desc, size, swDesc));

            showAlert("Success", "Product added successfully!", Alert.AlertType.INFORMATION);
            clearFields(); // Clear the fields after successful addition

        } catch (Exception e) {
            showAlert("Error", "Failed to add product: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private boolean isAnyFieldEmpty() {
        return nameField.getText().trim().isEmpty() ||
                swNameField.getText().trim().isEmpty() ||
                priceField.getText().trim().isEmpty() ||
                dietField.getText().trim().isEmpty() ||
                stockField.getText().trim().isEmpty() ||
                sizeField.getText().trim().isEmpty() ||
                descField.getText().trim().isEmpty() ||
                swDescField.getText().trim().isEmpty() ||
                categoryField.getValue() == null;
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleClearFields(ActionEvent event) {
        clearFields();
    }

    private void clearFields() {
        nameField.clear();
        swNameField.clear();
        priceField.clear();
        dietField.clear();
        stockField.clear();
        sizeField.clear();
        descField.clear();
        swDescField.clear();
        categoryField.setValue("burger"); // Reset to default category
    }

    @FXML
    private void handleDietOptions(ActionEvent event) {
        Stage dietOptionsStage = new Stage();
        dietOptionsStage.setTitle("Diet Restriction Options");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));

        for (String option : dietOptions) {
            Button btn = new Button(option);
            btn.setPrefWidth(200);
            btn.setOnAction(e -> {
                dietField.setText(option);
                dietOptionsStage.close();
            });
            vbox.getChildren().add(btn);
        }

        Scene scene = new Scene(vbox);
        dietOptionsStage.setScene(scene);
        dietOptionsStage.initModality(Modality.WINDOW_MODAL);
        dietOptionsStage.initOwner(((Node)event.getSource()).getScene().getWindow());
        dietOptionsStage.showAndWait();
    }

    @FXML
    private void handleSizeOptions(ActionEvent event) {
        Stage sizeOptionsStage = new Stage();
        sizeOptionsStage.setTitle("Size Options");

        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));

        for (String option : sizeOptions) {
            Button btn = new Button(option);
            btn.setPrefWidth(200);
            btn.setOnAction(e -> {
                sizeField.setText(option);
                sizeOptionsStage.close();
            });
            vbox.getChildren().add(btn);
        }

        Scene scene = new Scene(vbox);
        sizeOptionsStage.setScene(scene);
        sizeOptionsStage.initModality(Modality.WINDOW_MODAL);
        sizeOptionsStage.initOwner(((Node)event.getSource()).getScene().getWindow());
        sizeOptionsStage.showAndWait();
    }

    private void handlePreviewProduct(ActionEvent event) {
        try {
            // Check if all fields are filled
            if (isAnyFieldEmpty()) {
                showAlert("Input Error", "All fields are required for preview.", Alert.AlertType.ERROR);
                return;
            }

            // Retrieve field values
            String name = nameField.getText().trim();
            String swName = swNameField.getText().trim();
            String category = categoryField.getValue();
            double price;
            int stock;

            try {
                price = Double.parseDouble(priceField.getText().trim());
            } catch (NumberFormatException e) {
                showAlert("Input Error", "Please enter a valid number for price.", Alert.AlertType.ERROR);
                return;
            }

            try {
                stock = Integer.parseInt(stockField.getText().trim());
            } catch (NumberFormatException e) {
                showAlert("Input Error", "Please enter a valid number for stock.", Alert.AlertType.ERROR);
                return;
            }

            String diet = dietField.getText().trim();
            String desc = descField.getText().trim();
            String size = sizeField.getText().trim();
            String swDesc = swDescField.getText().trim();

            // Create a preview dialog
            Stage previewStage = new Stage();
            previewStage.setTitle("Product Preview");
            previewStage.initModality(Modality.WINDOW_MODAL);
            previewStage.initOwner(((Node)event.getSource()).getScene().getWindow());

            VBox previewBox = new VBox(10);
            previewBox.setPadding(new Insets(20));

            // Add product details to the preview
            previewBox.getChildren().addAll(
                    new Label("Category: " + category),
                    new Label("Name: " + name),
                    new Label("Swedish Name: " + swName),
                    new Label("Price: $" + String.format("%.2f", price)),
                    new Label("Diet Restriction: " + diet),
                    new Label("Stock: " + stock),
                    new Label("Size: " + size),
                    new Label("Description: " + desc),
                    new Label("Swedish Description: " + swDesc)
            );

            // Add confirmation buttons
            Button confirmButton = new Button("Confirm & Add");
            confirmButton.setOnAction(e -> {
                try {
                    // Add the product to the database
                    dao.addProduct(category, new Product_1(0, name, swName, price, diet, stock, desc, size, swDesc));
                    showAlert("Success", "Product added successfully!", Alert.AlertType.INFORMATION);
                    clearFields();
                    previewStage.close();
                } catch (Exception ex) {
                    showAlert("Error", "Failed to add product: " + ex.getMessage(), Alert.AlertType.ERROR);
                    ex.printStackTrace();
                }
            });

            Button cancelButton = new Button("Cancel");
            cancelButton.setOnAction(e -> previewStage.close());

            // Layout for buttons
            javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(10);
            buttonBox.getChildren().addAll(confirmButton, cancelButton);
            buttonBox.setPadding(new Insets(10, 0, 0, 0));
            previewBox.getChildren().add(buttonBox);

            Scene previewScene = new Scene(previewBox, 400, 450);
            previewStage.setScene(previewScene);
            previewStage.showAndWait();
        } catch (Exception e) {
            showAlert("Error", "Failed to preview product: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

}