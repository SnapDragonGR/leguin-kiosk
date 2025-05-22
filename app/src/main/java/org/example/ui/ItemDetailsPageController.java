package org.example.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.Babel;
import org.example.Cart;
import org.example.Item;

import java.io.InputStream;

public class ItemDetailsPageController {
  private final Babel b = Babel.getInstance();
  private Item currentItem;

  @FXML
  private ImageView itemImage;
  @FXML
  private Label nameLabel, descriptionLabel, priceLabel;
  @FXML
  private Button backButton, homeButton, addToCartButton;

  @FXML
  public void initialize() {
    updateText();
  }

  private void updateText() {
    backButton.setText(b.T("Back"));
    homeButton.setText(b.T("Home"));
    addToCartButton.setText(
        addToCartButton.getText().equals(b.T("Added to Cart!"))
            ? b.T("Added to Cart!")
            : b.T("Add to Cart")
    );

  }

  private void setAddedToCartState() {
    addToCartButton.setStyle(
        addToCartButton.getStyle() +
            "-fx-background-color: #388E3C;"
    );
    addToCartButton.setText(b.T("Added to Cart!"));
  }


  public void setItem(Item item) {
    this.currentItem = item;
    nameLabel.setText(item.getName());
    priceLabel.setText(b.T("%,d kr", item.price));

    if (item.getDescription() != null && !item.getDescription().isEmpty()) {
      descriptionLabel.setText(b.T(item.getDescription()));
      descriptionLabel.setVisible(true);
    } else {
      descriptionLabel.setVisible(false);
    }

    loadItemImage(item.getEnglishName());

    addToCartButton.setStyle(
        "-fx-font-size: 24px; -fx-padding: 15 30; " +
            "-fx-background-color: #4CAF50; -fx-text-fill: white; " +
            "-fx-background-radius: 15;"
    );
    addToCartButton.setText(b.T("Add to Cart"));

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
  private void handleBack() {
    SceneManager.getInstance().goBack();
  }

  @FXML
  private void handleHome() {
    SceneManager.getInstance().goHome();
  }
}
