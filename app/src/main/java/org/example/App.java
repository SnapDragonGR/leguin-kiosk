package org.example;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Predicate;

import javafx.application.Application;
import javafx.stage.Stage;

import org.example.ui.SceneManager;
import static org.example.Babel.$;

public class App extends Application {


	@Override
	public void start(Stage stage) throws IOException {
		// Temporarily disable Babel initialization for testing

    try {
        Babel.initialize(new DatabaseManager().getConnection());
    } catch (SQLException e) {
        System.err.println("Failed to initialize Babel");
        System.exit(1);
    }


		SceneManager.getInstance().setMainStage(stage);
		stage.setTitle("Kiosk");
		stage.setWidth(1920);
		stage.setHeight(1080);
		stage.show();
		SceneManager.getInstance().loadWelcomePage();
	}



	public static void main(String[] args) {
		checkAllItemPictures();
		launch(args);
	}

	public static void checkAllItemPictures() {
		DatabaseManager db = new DatabaseManager();
		Item.loadItems().stream().filter(Predicate.not(Item::hasPicture)).forEach(x -> {
			System.out.printf("Missing picture for ‘%s’\n", x.getEnglishName());
			db.loadItemPics(x.category, x.getEnglishName());
		});
	}
}