package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.event.ActionEvent;

import java.io.File;
import javafx.scene.control.Label;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;



public class EditProductController {

  @FXML private TextField idField;
  @FXML private TextField nameField;
  @FXML private TextField descField;
  @FXML private TextField priceField;
  @FXML private Label selectedFileLabel;


  private final DatabaseDAO_1 dao = new DatabaseDAO_1();
  private File currentImageFile = null;


  @FXML
  private void onUpdateClicked() {
    try {
      // 1. Validate all inputs first
      if (idField.getText().trim().isEmpty() ||
          nameField.getText().trim().isEmpty() ||
          descField.getText().trim().isEmpty() ||
          priceField.getText().trim().isEmpty()) {

        showAlert("Error", "All fields are required");
        return;
      }

      // 2. Parse numbers (will throw NumberFormatException if invalid)
      int id = Integer.parseInt(idField.getText().trim());
      double price = Double.parseDouble(priceField.getText().trim());

      // 3. Prepare update data
      Map<String, Object> updatedData = new HashMap<>();
      updatedData.put("name", nameField.getText().trim());
      updatedData.put("description", descField.getText().trim());
      updatedData.put("price", price);

      // 4. Execute update (void method)
      dao.editProduct("products", "id", id, updatedData);

      if (currentImageFile != null) {
        // databasController.saveItemPicToDB(name, category, currentImageFile.getAbsolutePath());
        //DatabaseManager dbm = new DatabaseManager();
        //dbm.saveItemPicToDB(name, category, currentImageFile.getAbsolutePath());
        
    }

      // 5. If we get here, assume success
      showAlert("Success", "Product updated successfully");
      clearFields();

    } catch (NumberFormatException e) {
      showAlert("Input Error", "ID must be a whole number and Price must be a number");
    } catch (SQLException e) {
      showAlert("Database Error", "Failed to update: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void clearFields() {
    idField.clear();
    nameField.clear();
    descField.clear();
    priceField.clear();
    currentImageFile = null;
    selectedFileLabel.setText("No file selected");
  }

  @FXML
    private void handleClearFields(ActionEvent event) {
        clearFields();
    }


  private void showAlert(String title, String message) {
    Alert alert = new Alert(AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  @FXML
    private void handleFileClick(ActionEvent event) {
        selectedFileLabel.setText("No file selected");
        final FileChooser fileChooser = new FileChooser();
        
        fileChooser.setTitle("Select image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        
        File selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            // Check max size 50mb
            if (selectedFile.length() > 50_000_000 ) {
                //showAlert("Error", "File is too large. Maximum size is 50MB.", Alert.AlertType.ERROR);
                //return;
                throw new IllegalArgumentException("Error file to large");
            }
            
            // Update the current image file
            currentImageFile = selectedFile;
            
            // show selected file
            selectedFileLabel.setText("Selected: " + selectedFile.getName());
            System.out.println("Selected file: " + selectedFile.getAbsolutePath());
            //return selectedFile.getAbsolutePath();
        }

    }

}