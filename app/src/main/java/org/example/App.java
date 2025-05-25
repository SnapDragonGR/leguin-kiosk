package org.example;

import java.io.*;
import java.sql.*;

import javafx.application.Application;
import javafx.stage.Stage;

import org.example.ui.SceneManager;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {

		SceneManager.getInstance().setMainStage(primaryStage);
		Babel b = Babel.getInstance();

		primaryStage.setTitle(b.T("Kiosk"));
		primaryStage.setWidth(1920);
		primaryStage.setHeight(1080);
		primaryStage.show();

		if (false)
			SceneManager.getInstance().loadAdminPage();
		else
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