package org.example.ui;

import java.io.InputStream;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import org.example.*;
import static org.example.Babel.$;

public class ItemDetailsPageController {
	private Item currentItem;

	@FXML
	private ImageView itemImage;
	@FXML
	private Label nameLabel, descriptionLabel, priceLabel;
	@FXML
	private Button backButton, homeButton, addToCartButton, cartButton;

	@FXML
	public void initialize() {
		updateText();
	}

	private void updateText() {
		backButton.setText($("Back"));
		homeButton.setText($("Home"));
		cartButton.setText($("View Cart"));
		addToCartButton.setText("Add to Cart");
	}

	private void updateAddToCart() {
		boolean oos = currentItem.stock == Cart.getInstance().count(currentItem);
		addToCartButton.setText($(oos ? "Out of Stock" : "Add to Cart"));
		addToCartButton.setDisable(oos);
	}

	private void setAddedToCartState() {
		var b = addToCartButton;
		b.setDisable(true);
		b.setText($("Added to Cart!"));
		PauseTransition pause = new PauseTransition(Duration.seconds(1));
		pause.setOnFinished(e -> updateAddToCart());
		pause.playFromStart();
	}

	public void setItem(Item item) {
		this.currentItem = item;
		updateAddToCart();
		nameLabel.setText(item.getName());
		priceLabel.setText($("%,d kr", item.price));

		descriptionLabel.setText(item.getDescription());
		descriptionLabel.setVisible(
			item.getDescription() != null
			&& !item.getDescription().isEmpty());

		loadItemImage(item.getEnglishName());

		addToCartButton.setOnAction(e -> {
			Cart.getInstance().add(item);
			setAddedToCartState();
		});
	}

	private void loadItemImage(String itemName) {
		String imagePath = "/images/" + itemName.toLowerCase().replace(" ", "-") + ".png";
		try {
			InputStream is = getClass().getResourceAsStream(imagePath);
			if (is == null) {
				imagePath = "/images/placeholder.png";
				is = getClass().getResourceAsStream(imagePath);
				if (is == null) {
					System.err.println("Could not load image: " + imagePath);
					return;
				}
			}
			itemImage.setImage(new Image(is));
		} catch (Exception e) {
			System.err.println("Error loading image: " + imagePath);
		}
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