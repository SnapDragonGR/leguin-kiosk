package org.example.ui;

import java.io.InputStream;
import java.util.*;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Pair;

import org.example.Babel;
import org.example.DatabaseManager;

public class CategoryPageController {
	private final Babel b = Babel.getInstance();

	@FXML
	private Button backButton, homeButton, cartButton;

	@FXML
	private Text titleText;

	@FXML
	private FlowPane categoryPane;

	@FXML
	public void initialize() {
		loadCategories();
		updateText();
	}

	@FXML
	public void handleCheckout() {
		SceneManager.getInstance().goToCheckoutCart();
	}

	@FXML
	public void handleHome() {
		SceneManager.getInstance().goHome();
	}

	@FXML
	private void handleBack() {
		SceneManager.getInstance().goBack();
	}

	private void updateText() {
		backButton.setText(b.T("Back"));
		homeButton.setText(b.T("Home"));
		titleText.setText(b.T("Menu Categories"));
		cartButton.setText(b.T("View Cart"));
	}

	private void loadCategories() {
		Map<String, Pair<String, String>> displayToTable = new HashMap<>();
		displayToTable.put("Burgers",  new Pair<>("Burger",  "burger"));
		displayToTable.put("Drinks",   new Pair<>("Drinks",  "drink"));
		displayToTable.put("Fries",    new Pair<>("Fries",   "fries"));
		displayToTable.put("Desserts", new Pair<>("Dessert", "dessert"));
		displayToTable.put("Meals",    new Pair<>("Meal",    "meal"));
		displayToTable.put("Nuggets",  new Pair<>("Nuggets", "nugget"));
		displayToTable.put("Sauces",   new Pair<>("Sauce",   "sauce"));

		Map<String, String> displayToImage = new HashMap<>();
		displayToImage.put("Burgers",  "/images/burgers.png");
		displayToImage.put("Drinks",   "/images/drinks.png");
		displayToImage.put("Fries",    "/images/fries.png");
		displayToImage.put("Desserts", "/images/desserts.png");
		displayToImage.put("Meals",    "/images/meal.png");
		displayToImage.put("Nuggets",  "/images/nuggets.png");
		displayToImage.put("Sauces",   "/images/sauce.png");

		DatabaseManager db = new DatabaseManager();
		Set<String> tables = db.getTableNames();

		for (String displayName : displayToTable.keySet()) {
			Pair<String, String> p = displayToTable.get(displayName);
			if (tables.contains(p.getValue())) {
				categoryPane.getChildren().add(
					createCategoryBox(
						displayName,
						p.getKey(),
						p.getValue(),
						displayToImage.get(displayName)
					)
				);
			}
		}
	}

	private VBox createCategoryBox(String displayName, String titleName,
	                               String tableName, String resourcePath)
	{
		Image img = loadImage(resourcePath);
		ImageView iv = new ImageView(img);
		iv.setFitWidth(250);
		iv.setFitHeight(250);

		Label label = new Label(b.T(displayName));
		label.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333333;");

		VBox box = new VBox(15, iv, label);
		box.setAlignment(Pos.CENTER);
		box.setStyle(
            "-fx-cursor: hand;" +
            "-fx-background-color: #f0f0f0;" +
            "-fx-background-radius: 15;" +
            "-fx-padding: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);" +
            "-fx-min-width: 300;" +
            "-fx-min-height: 350;"
		);
		box.setOnMouseEntered(e ->
			box.setStyle(box.getStyle() +
						 "-fx-background-color: #f8f8f8;" +
						 "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 4);"
			)
		);
		box.setOnMouseExited(e ->
			box.setStyle(box.getStyle().replace("-fx-background-color: #f8f8f8;", "-fx-background-color: white;")
				.replace("rgba(0,0,0,0.3), 15, 0, 0, 4", "rgba(0,0,0,0.2), 10, 0, 0, 2")
			)
		);

		box.setOnMouseClicked(e -> handleCategoryClick(titleName, tableName));
		return box;

	}

	private void handleCategoryClick(String titleName, String tableName) {
		SceneManager.getInstance().goToItemScreen(titleName, tableName);
	}

	private Image loadImage(String path) {
		InputStream is = getClass().getResourceAsStream(path);
		if (is == null) {
			System.err.println("Could not find image: " + path);
			return new Image("data:image/png;base64," +
							 "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGMA" +
							 "AQAABQABDQottAAAAABJRU5ErkJggg==");
		}
		return new Image(is);
	}
}