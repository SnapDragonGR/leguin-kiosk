package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // Top: Main menu header (with DB status)
        MainMenu header = new MainMenu();
        root.setTop(header.getView());


        CategoryScreen categories = new CategoryScreen(root);
        root.setCenter(categories.getView());

        Scene scene = new Scene(root, 1920, 1080);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Kiosk");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}