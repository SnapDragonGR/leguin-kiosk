package org.example.Product;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainMenuController implements Initializable {

    @FXML private Label headerLabel;
    @FXML private Button viewButton;
    @FXML private Button editButton;
    @FXML private Button createMeal;
    private DatabaseDAO_1 databaseDAO;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        DatabaseDAO_1= new DatabaseDAO_1();
    }

    @FXML
    private void handleViewButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/viewProduct.fxml"));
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
            URL fxmlLocation = getClass().getResource("/add_product.fxml");
            if (fxmlLocation == null) {
                throw new IOException("FXML file not found at: /add_product.fxml");
            }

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

    @FXML
    private void openDynamicProductForm(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/dynamic_add_product.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Dynamic Product Form");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(((Node)event.getSource()).getScene().getWindow());
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Could not open dynamic form: ", e.getMessage(), Alert.AlertType.ERROR);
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
            URL fxmlLocation = getClass().getResource("/product_search.fxml");
            if (fxmlLocation == null) {
                throw new IOException("FXML file not found at: /product_search.fxml");
            }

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
    private void handleCreateMealbutton(ActionEvent event) {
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
            showAlert("FXML Error",
                    "Could not open meal creation view",
                    "Error: " + e.getMessage(),
                    Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
}