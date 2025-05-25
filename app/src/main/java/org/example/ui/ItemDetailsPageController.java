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

public class ItemDetailsPageController {
	private final Babel b = Babel.getInstance();
	private Item currentItem;

	@FXML
	private ImageView itemImage;
	@FXML
	private Label nameLabel, descriptionLabel, priceLabel;
	@FXML
	private Button backButton, homeButton, addToCartButton, cartButton;

	private Boolean buttonDisabled = false;
	private final String addToCartButtonStyle =
		"-fx-font-size: 24px; -fx-padding: 15 30; " +
        "-fx-background-color: #4CAF50; -fx-text-fill: white; " +
        "-fx-background-radius: 15;";

	@FXML
	public void initialize() {
		updateText();
	}

	private void updateText() {
		backButton.setText(b.T("Back"));
		homeButton.setText(b.T("Home"));
		addToCartButton.setText(b.T("Add to Cart"));
		cartButton.setText(b.T("View Cart"));
	}

	private void setAddedToCartState() {
		if (buttonDisabled)
			return;
		addToCartButton.setStyle(
			addToCartButtonStyle + "-fx-background-color: #388E3C;");
		addToCartButton.setText(b.T("Added to Cart!"));
		PauseTransition pause = new PauseTransition(Duration.seconds(1));
		pause.setOnFinished(e -> {
			addToCartButton.setText(b.T("Add to Cart"));
			addToCartButton.setStyle(addToCartButtonStyle);
			buttonDisabled = false;
		});
		pause.play();
	}

	public void setItem(Item item) {
		this.currentItem = item;
		nameLabel.setText(item.getName());
		priceLabel.setText(b.T("%,d kr", item.price));

		descriptionLabel.setText(b.T(item.getDescription()));
		descriptionLabel.setVisible(
			item.getDescription() != null
		    && !item.getDescription().isEmpty());

		loadItemImage(item.getEnglishName());

		addToCartButton.setStyle(addToCartButtonStyle);
		addToCartButton.setOnAction(e -> {
			Cart.getInstance().addItem(item);
			setAddedToCartState();
		});
	}

	private void loadItemImage(String itemName) {
		String imagePath = "/images/" + itemName.toLowerCase() + ".png";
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