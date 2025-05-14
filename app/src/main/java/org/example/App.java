package org.example;

import java.io.IOException;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
		Babel b = Babel.getInstance();

		// FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
		// Parent root = loader.load();

		BorderPane root = new BorderPane();
		MainMenu header = new MainMenu();
		cart sharedCart = new cart();
		root.setTop(header.getView());
		root.setCenter(new CategoryScreen(root,sharedCart).getView());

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