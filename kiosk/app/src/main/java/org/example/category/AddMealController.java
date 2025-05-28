package org.example.category;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.checkerframework.checker.units.qual.A;
import org.example.DBConnection_1;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;


public class AddMealController {

    @FXML private TextField nameField;
    @FXML private TextField swNameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private TextField dietField;
    @FXML private TextField sizeField;
    @FXML private TextArea descField;
    @FXML private TextArea swDescField;
    @FXML private ImageView imageView;
    @FXML private Button backButton;
    @FXML private Button createMealButton;

    // to hold the raw bytes of the selected image
    private byte[] imageBytes;

    @FXML
    public void handleChooseImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Meal Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File selectedFile = fileChooser.showOpenDialog(imageView.getScene().getWindow());

        if (selectedFile != null) {
            try (FileInputStream fis = new FileInputStream(selectedFile);
                 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

                byte[] buf = new byte[1024];
                int bytesRead;
                while ((bytesRead = fis.read(buf)) != -1) {
                    bos.write(buf, 0, bytesRead);
                }

                imageBytes = bos.toByteArray();
                imageView.setImage(new Image(new FileInputStream(selectedFile)));

            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Image Error",
                        "Could not load image: " + e.getMessage());
            }
        }
    }


    @FXML
    public void handleCreateMeal(ActionEvent event) {
        try {
            // Validate inputs
            String name = nameField.getText().trim();
            String swName = swNameField.getText().trim();
            String desc = descField.getText().trim();
            String swDesc = swDescField.getText().trim();
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            String diet = dietField.getText().trim();
            boolean kidsSize = Boolean.parseBoolean(sizeField.getText().trim());

            if (name.isEmpty() || price.signum() < 0 || imageBytes == null) {
                showAlert(Alert.AlertType.WARNING, "Validation Error",
                        "Please fill in all required fields and choose an image.");
                return;
            }

            // Create and save meal
            Meal meal = new Meal();
            meal.setName(name);
            meal.setNameSwedish(swName);
            meal.setDescription(desc);
            meal.setDescriptionSwedish(swDesc);
            meal.setPrice(price);
            meal.setStock(stock);
            meal.setDietRestriction(diet);
            meal.setImage(imageBytes);
            meal.setKidsSize(kidsSize);

            int newId = mealsCRUD.addMeal(meal);

            if (newId > 0) {
                meal.setId(newId); // Make sure to set the generated ID
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Meal created with ID: " + newId);

                // Open product addition window
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/mealAddProduct.fxml"));
                    Parent root = loader.load();

                    mealAddProductController controller = loader.getController();
                    controller.setMealId(newId); // Pass the new meal ID

                    // Close current window
                    Stage currentStage = (Stage) nameField.getScene().getWindow();
                    currentStage.close();

                    // Show product addition window
                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Add Products to Meal");
                    stage.show();
                } catch (IOException e) {
                    showAlert(Alert.AlertType.ERROR, "Error",
                            "Could not open product addition window: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to create meal.");
            }
        } catch (NumberFormatException nfe) {
            showAlert(Alert.AlertType.ERROR, "Format Error",
                    "Price and stock must be numeric values.");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Unexpected Error",
                    ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("previous_screen.fxml"));
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error",
                    "Could not return to previous screen.");
        }
    }


    public void showAlert(Alert.AlertType type, String title, String content){
        Alert a = new Alert(type,content,ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void clearForm(){
        nameField.clear();
        swNameField.clear();
        priceField.clear();
        stockField.clear();
        dietField.clear();
        sizeField.clear();
        descField.clear();
        swDescField.clear();
        imageView.setImage(null);
        imageBytes = null;
    }
}