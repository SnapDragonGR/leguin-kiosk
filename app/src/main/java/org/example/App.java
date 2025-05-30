package org.example;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import static org.example.Babel.$;
import org.example.ui.SceneManager;

import javafx.application.Application;
import javafx.stage.Stage;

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
		List<Item> items =  Item.loadItems();
		boolean itmsHavePic = true;
		for (Item itm : items) {
			if (!itm.hasPicture()) {
				System.out.println("Misisng picture for: " + itm.getEnglishName());
				db.loadItemPics(itm.getCategory(), itm.getEnglishName());
				itmsHavePic = false;
			}
		}
		if (itmsHavePic) {
			System.out.println("All items have their picture");
		}
	}
}