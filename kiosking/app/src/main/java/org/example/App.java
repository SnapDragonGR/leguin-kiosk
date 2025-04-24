package org.example;

import java.net.URL;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the FXML file from resources folder
            URL fxmlLocation = Objects.requireNonNull(
                getClass().getResource("/main_menu.fxml"),
                "FXML file 'viewProduct.fxml' not found!"
            );
            System.out.println("FXML URL: " + fxmlLocation);

            // Load the FXML
            Parent root = FXMLLoader.load(fxmlLocation);
            // Set up the scene and stage
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Main Menu");
            primaryStage.show();

        } catch (Exception e) {
            // Print any loading error
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
