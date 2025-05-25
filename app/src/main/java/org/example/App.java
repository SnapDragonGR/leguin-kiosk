package org.example;

import java.io.*;
import java.sql.*;

import javafx.application.Application;
import javafx.stage.Stage;

import org.example.ui.SceneManager;
import static org.example.Babel.$;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
		SceneManager.getInstance().setMainStage(stage);
		stage.setTitle($("Kiosk"));
		stage.setWidth(1920);
		stage.setHeight(1080);
		stage.show();

		if (false)
			SceneManager.getInstance().loadAdminPage();
		else
			SceneManager.getInstance().loadWelcomePage();
    }

    public static void main(String[] args) {
		try {
			Babel.initialize(new DatabaseManager().getConnection());
		} catch (SQLException e) {
			System.err.println("Failed to initialize Babel");
			System.exit(1);
		}
        launch(args);
    }
}