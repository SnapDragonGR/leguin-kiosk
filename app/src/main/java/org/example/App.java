package org.example;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.example.ui.SceneManager;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
		SceneManager.getInstance().setMainStage(primaryStage);
		Babel b = Babel.getInstance();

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

		checkAllItemPictures();
        launch(args);
    }

	// checks whether items have picture, if not tries to load them
	public static void checkAllItemPictures() {
		DatabaseManager db = new DatabaseManager();
		List<Item> items =  Item.loadItems();
		boolean itmsHavePic = true;
		for (Item itm : items) {
			if (!itm.hasPicture()) {
				System.out.println("Misisng picture for: " + itm.getEnglishName());
				db.loadItemPics(itm.getTableName(), itm.getEnglishName());
				itmsHavePic = false;
			}
		}
		if (itmsHavePic) {
			System.out.println("All items have their picture");
		}

	}
}