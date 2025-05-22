package org.example.ui;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.example.Babel;
import org.example.DatabaseManager;
import org.example.Item;

import java.io.InputStream;
import java.util.List;

public class ItemPageController {
    private final Babel b = Babel.getInstance();
    private List<Item> items;
    private String tableName;

    @FXML
    private FlowPane itemPane;
    @FXML
    private Label titleLabel;
    @FXML
    private TextField searchField;
    @FXML
    private Button backButton, homeButton;

    @FXML
    public void initialize() {
        updateText();
        setupSearch();
    }

    private void updateText() {
        backButton.setText(b.T("Back"));
        homeButton.setText(b.T("Home"));
        searchField.setPromptText(b.T("Search"));
    }

    public void setupScreen(String title, String table) {
        this.tableName = table;
        titleLabel.setText(b.T(title));
        
        DatabaseManager db = new DatabaseManager();
        items = db.loadObjects(table);
        displayItems(items);
    }

    private void setupSearch() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (items != null) {
                List<Item> filtered = items.stream()
                    .filter(item -> item.getName().toLowerCase()
                        .contains(newValue.toLowerCase()))
                    .toList();
                displayItems(filtered);
            }
        });
    }

    private VBox createItemCard(Item item) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-cursor: hand;" +
            "-fx-background-color: #f0f0f0;" +
            "-fx-background-radius: 15;" +
            "-fx-padding: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);" +
            "-fx-min-width: 250;" +
            "-fx-min-height: 300;"
        );

        ImageView imageView = new ImageView();
        imageView.setFitWidth(200);
        imageView.setFitHeight(200);
        loadItemImage(item.getEnglishName(), imageView);

        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        nameLabel.setWrapText(true);
        nameLabel.setAlignment(Pos.CENTER);

        Label priceLabel = new Label(b.T("%,d kr", item.price));
        priceLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: #2196F3;");

        card.getChildren().addAll(imageView, nameLabel, priceLabel);

        // hover effects
        card.setOnMouseEntered(e -> 
            card.setStyle(card.getStyle() +
                "-fx-background-color: #f8f8f8;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 4);"
            )
        );
        
        card.setOnMouseExited(e -> 
            card.setStyle(card.getStyle()
                .replace("-fx-background-color: #f8f8f8;", "-fx-background-color: #f0f0f0;")
                .replace("rgba(0,0,0,0.3), 15, 0, 0, 4", "rgba(0,0,0,0.2), 10, 0, 0, 2")
            )
        );

        card.setOnMouseClicked(e -> showItemDetails(item));
        return card;
    }

    private void loadItemImage(String itemName, ImageView imageView) {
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
            imageView.setImage(new Image(is));
        } catch (Exception e) {
            System.err.println("Error loading image: " + imagePath);
        }
    }

    private void displayItems(List<Item> itemsToDisplay) {
        itemPane.getChildren().clear();
        for (Item item : itemsToDisplay) {
            itemPane.getChildren().add(createItemCard(item));
        }
    }

    private void showItemDetails(Item item) {
        SceneManager.getInstance().goToItemDetails(item);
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