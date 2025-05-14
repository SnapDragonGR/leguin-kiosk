package org.example.ui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.*;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.*;

import java.util.List;

public class ItemPageController {
    @FXML private BorderPane mainContainer;
    @FXML private Label titleLabel;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private FlowPane itemPane;
    @FXML private Button backButton;
    @FXML private Button homeButton;

    private final ObservableList<VBox> allItems = FXCollections.observableArrayList();
    private String tableName;
    private String displayName;
    private final DatabaseManager db = new DatabaseManager();

    @FXML
    public void initialize() {
        setupSearchListener();
    }

    public void setupScreen(String displayName, String tableName) {
        this.displayName = displayName;
        this.tableName = tableName;
        titleLabel.setText(displayName + " Menu");
        loadItems();
    }

    private void setupDefaultTexts() {
        searchButton.setText("Search");
        searchField.setPromptText("Search");
        backButton.setText("← Back");
        homeButton.setText("Home");
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            itemPane.getChildren().setAll(
                allItems.stream()
                    .filter(card -> {
                        Label nameLabel = (Label) card.getChildren().get(0);
                        return nameLabel.getText().toLowerCase()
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
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-padding: 10; " +
            "-fx-border-color: #ddd; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5;"
        );

        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 16px;");

        Label priceLabel = new Label(String.format("%d kr", item.getPrice()));
        priceLabel.setStyle("-fx-font-size: 14px;");

        tryLoadItemImage(item.getName(), nameLabel);
        card.getChildren().addAll(nameLabel, priceLabel);
        card.setOnMouseClicked(e -> showItemDetails(item));

        return card;
    }

    private void tryLoadItemImage(String itemName, Label nameLabel) {
        try {
            Image img = new Image(getClass().getResourceAsStream("/images/" + itemName + ".png"));
            if (!img.isError()) {
                ImageView itemView = new ImageView(img);
                itemView.setFitHeight(80);
                itemView.setPreserveRatio(true);
                nameLabel.setGraphic(itemView);
            }
        } catch (Exception e) {
            System.out.println("Image not found for: " + itemName);
        }
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText();
        List<String> searchResults = db.getSearchRes(searchText, tableName);
        displaySearchResults(searchResults);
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
        VBox details = new VBox(20);
        details.setPadding(new Insets(20));
        details.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Details for: " + item.getName());
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label priceLabel = new Label(String.format("Price: %.2f kr", (double)item.getPrice()));
        Label dietLabel = new Label("Diet restrictions: " + item.getDietRestriction());
        Label stockLabel = new Label("Stock: " + item.getStock());
        Label descLabel = new Label("Description: " + item.getDescription());

        priceLabel.setStyle("-fx-font-size: 18px;");
        dietLabel.setStyle("-fx-font-size: 18px;");
        stockLabel.setStyle("-fx-font-size: 18px;");
        descLabel.setStyle("-fx-font-size: 18px;");
        
        descLabel.setMaxWidth(400);
        descLabel.setWrapText(true);

        Button addToCartBtn = new Button("Add to cart");
        addToCartBtn.setOnAction(e -> System.out.println(item + " added to cart"));

        tryLoadItemImage(item.getName(), title);
        tryLoadCartImage(addToCartBtn);

        details.getChildren().addAll(title, priceLabel, dietLabel, 
            stockLabel, descLabel, addToCartBtn);

        SceneManager.getInstance().setContent(details);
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