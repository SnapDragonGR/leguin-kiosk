// src/main/java/org/example/App.java
package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // Top: Main menu header (with DB status)
        MainMenu header = new MainMenu();
        root.setTop(header.getView());

        // Center: category browsing (now DB-driven)
        CategoryScreen categories = new CategoryScreen();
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