package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/kioskdb?user=root&password=2005clEb&useSSL=false&allowPublicKeyRetrieval=true");

        } catch (SQLException e) {
            System.out.println("An error has occurred: " + e.getMessage());
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));

        // Get screen dimensions
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        Parent root = loader.load();
        primaryStage.setTitle("Le Guin's Burgers Kiosk");

        // Set the scene size to match the screen
        Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
        primaryStage.setScene(scene);

        // Set stage to full screen with
        primaryStage.setMaximized(true);
        primaryStage.setFullScreen(true);

        primaryStage.show();
    }
}
