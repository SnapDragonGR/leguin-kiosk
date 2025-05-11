package org.example;

import java.io.*;
import java.sql.*;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Rectangle2D;

import org.example.Babel;
import org.example.DatabaseManager;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
		Babel b = Babel.getInstance();

		// FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
		// Parent root = loader.load();

		BorderPane root = new BorderPane();
		MainMenu header = new MainMenu();
		root.setTop(header.getView());
		root.setCenter(new CategoryScreen(root).getView());

        Scene scene = new Scene(root, 1920, 1080);
        primaryStage.setScene(scene);
        primaryStage.setTitle(b.T("Kiosk"));
        primaryStage.show();
    }

    public static void main(String[] args) {
		try {
			Babel.getInstance().initialize(
				(new DatabaseManager()).getConnection());
		} catch (SQLException e) {
			System.err.println("Failed to initialize Babel");
			System.exit(1);
		}
        launch(args);
    }
}