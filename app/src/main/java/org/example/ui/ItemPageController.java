package org.example.ui;

import java.util.List;
import java.io.InputStream;

import javafx.animation.*;
import javafx.collections.*;
import javafx.fxml.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.util.Duration;


import org.example.*;

public class ItemPageController {
    @FXML private BorderPane mainContainer;
    @FXML private Label titleLabel;
    @FXML private TextField searchField;
    @FXML private FlowPane itemPane;
    @FXML private Button backButton;
    @FXML private Button homeButton;

    private String tableName;
    private String displayName;
	private final Babel b = Babel.getInstance();
    private final DatabaseManager db = new DatabaseManager();
    private final ObservableList<VBox> allItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupSearchListener();
		updateTexts();
    }

    public void setupScreen(String displayName, String tableName) {
        this.displayName = displayName;
        this.tableName = tableName;
        titleLabel.setText(b.T(displayName + " Menu"));
        loadItems();
    }

    private void updateTexts() {
        searchField.setPromptText(b.T("Search"));
        backButton.setText(b.T("Back"));
        homeButton.setText(b.T("Home"));
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            itemPane.getChildren().setAll(
                allItems.stream()
                    .filter(card -> {
                        Label nameLabel = (Label)card.getChildren().get(0);
                    return nameLabel
						.getText()
						.toLowerCase()
                        .contains(newVal.toLowerCase());
                    })
                    .toList()
            );
        });
    }

    private void loadItems() {
        try {
            List<Item> items = db.loadObjects(tableName);
            for (Item item : items) {
                VBox card = createItemCard(item);
                allItems.add(card);
            }
            itemPane.getChildren().addAll(allItems);
        } catch (Exception e) {
            System.out.println("Error loading items: " + e.getMessage());
        }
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
        tryLoadItemImage(item.getEnglishName(), imageView);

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


    private void tryLoadItemImage(String itemName, ImageView imageView) {
        String imagePath = "/images/" + itemName.toLowerCase() + ".png";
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
        imageView.setPreserveRatio(true);
    }


    private void displaySearchResults(List<String> searchResults) {
        itemPane.getChildren().clear();
        for (String itemName : searchResults) {
            VBox card = createSearchResultCard(itemName);
            itemPane.getChildren().add(card);
        }
    }

    private VBox createSearchResultCard(String itemName) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-padding: 10; " +
            "-fx-border-color: #ddd; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5;"
        );

        Label nameLabel = new Label(itemName);
        nameLabel.setStyle("-fx-font-size: 16px;");

        Label categoryLabel = new Label("Category: " + displayName);
        categoryLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gray;");

        card.getChildren().addAll(nameLabel, categoryLabel);
        card.setOnMouseClicked(e -> {
            try {
                Item item = findItemByName(itemName);
                if (item != null) {
                    showItemDetails(item);
                }
            } catch (Exception ex) {
                System.out.println("Error loading item: " + ex.getMessage());
            }
        });

        return card;
    }

    private Item findItemByName(String itemName) {
        try {
            return db.loadObjects(tableName).stream()
                .filter(item -> item.getName().equalsIgnoreCase(itemName.trim()))
                .findFirst()
                .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private void showItemDetails(Item item) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(b.T("Item Details"));

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle(
            "-fx-background-color: white;" +
                "-fx-padding: 20;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);"
        );

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);

        ImageView imageView = new ImageView();
        imageView.setFitWidth(300);
        imageView.setFitHeight(300);
        tryLoadItemImage(item.getEnglishName(), imageView);

        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        Label priceLabel = new Label(b.T("%,d kr", item.price));
        priceLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #2196F3;");

        content.getChildren().addAll(imageView, nameLabel, priceLabel);

        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            Label descLabel = new Label(b.T(item.getDescription()));
            descLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666666;");
            descLabel.setWrapText(true);
            content.getChildren().add(descLabel);
        }

        dialogPane.setContent(content);

        dialogPane.getButtonTypes().addAll(ButtonType.CLOSE);
        Button closeButton = (Button) dialogPane.lookupButton(ButtonType.CLOSE);
        closeButton.setStyle(
            "-fx-background-color: #2196F3;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 5;"
        );
        closeButton.setText(b.T("Close"));

        dialog.showAndWait();
    }


    private void tryLoadCartImage(Button button) {
        try {
            Image img = new Image(getClass().getResourceAsStream("/images/Bag.png"));
            ImageView imgView = new ImageView(img);
            imgView.setFitHeight(80);
            imgView.setPreserveRatio(true);
            button.setGraphic(imgView);
        } catch (Exception e) {
            System.out.println("Cart icon not found");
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