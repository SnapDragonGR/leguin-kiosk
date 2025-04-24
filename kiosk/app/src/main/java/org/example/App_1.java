package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;


import javafx.stage.Stage;
public class App_1 extends Application {
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/viewProduct.fxml"));
        stage.setScene(new Scene(root));
        stage.setTitle("Product Viewer");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
