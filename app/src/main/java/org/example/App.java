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
import org.example.ui.SceneManager;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {

        SceneManager.getInstance().setMainStage(primaryStage);
		Babel b = Babel.getInstance();

		// FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
		// Parent root = loader.load();

		primaryStage.setTitle(b.T("Kiosk"));

    primaryStage.setWidth(1920);
    primaryStage.setHeight(1080);
    primaryStage.show();

    SceneManager.getInstance().loadWelcomePage();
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