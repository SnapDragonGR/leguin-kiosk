package org.example.ui;

import java.io.InputStream;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

import org.example.*;
import static org.example.Babel.$;

public class ItemPageController {
    private List<Item> items;
    private String tableName;

	@FXML private Text titleText;
    @FXML private Button backButton, cartButton, homeButton;
	@FXML private FlowPane itemPane;

    @FXML
    public void initialize() {
        updateText();
    }

    private void updateText() {
        backButton.setText($("Back"));
        homeButton.setText($("Home"));
        cartButton.setText($("View Cart"));
    }

    public void setupScreen(String title, String table) {
        this.tableName = table;
        titleText.setText($(title));

        DatabaseManager db = new DatabaseManager();
        displayItems(items = db.loadObjects(table));
    }

    private VBox createItemCard(Item item) {
		Image img = loadImage(item.getEnglishName());
		ImageView iv = new ImageView(img);
		iv.setFitWidth(250);
		iv.setFitHeight(250);

		Label label = new Label(item.getName());
		label.setStyle("""
			-fx-font-size: 28px;
			-fx-font-weight: bold;
			-fx-text-fill: #333333;
		""");

		Label price = new Label($("%,d kr", item.price));
        price.setStyle("""
			-fx-font-size: 20px;
			-fx-text-fill: #2196F3;
		""");

		VBox box = new VBox(15, iv, label, price);
		box.setAlignment(Pos.CENTER);
		box.setStyle("""
            -fx-cursor: hand;
            -fx-background-color: #f0f0f0;
            -fx-background-radius: 15;
            -fx-padding: 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);
            -fx-min-width: 300;
            -fx-min-height: 350;
		""");
		box.setOnMouseEntered(e -> {
			box.setStyle(box.getStyle() + """
				-fx-background-color: #f8f8f8;
				-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 4);
			""");
		});
		box.setOnMouseExited(e ->
			box.setStyle(box.getStyle().replace(
				"-fx-background-color: #f8f8f8;",
				"-fx-background-color: white;"
			).replace(
				"rgba(0,0,0,0.3), 15, 0, 0, 4",
				"rgba(0,0,0,0.2), 10, 0, 0, 2"
			))
		);
		box.setOnMouseClicked(e -> showItemDetails(item));
		return box;
    }

    private Image loadImage(String name) {
		String path = "/images/" + name.toLowerCase().replace(" ", "-") + ".png";
		InputStream is = getClass().getResourceAsStream(path);
		if (is == null) {
			System.err.println("Could not find image: " + path);
			return new Image("data:image/png;base64,"
							 + "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAA"
							 + "AC0lEQVR4nGMAAQAABQABDQottAAAAABJRU5ErkJggg==");
		}
		return new Image(is);
    }

    private void displayItems(List<Item> itemsToDisplay) {
		var xs = itemPane.getChildren();
        xs.clear();
		itemsToDisplay.stream()
			.map(this::createItemCard)
			.forEachOrdered(xs::add);
    }

    private void showItemDetails(Item item) {
        SceneManager.getInstance().goToItemDetails(item);
    }

    @FXML
    public void handleCheckout() {
        SceneManager.getInstance().goToCheckoutCart();
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().goBack();
    }

    @FXML
    private void handleHome() {
        SceneManager.getInstance().goHome();
    }
}