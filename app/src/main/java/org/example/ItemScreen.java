package org.example;
import java.io.IOException;
import java.util.List;
import javafx.scene.control.Label;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;  // For FXMLLoader
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

/**
 * Menu system.
 */
public class ItemScreen {
    private final VBox view;
    private final ObservableList<VBox> allItems = FXCollections.observableArrayList(); //vbox for searchB
    private final cart cart = new cart();
    
    
    public cart getCart(){
        return cart;
    }

    public ItemScreen(String displayName, String tableName, BorderPane root, Parent previousView) {
        view = new VBox(10);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);

		Babel b = Babel.getInstance();
        // back button
        Button back = new Button(b.T("Back"));
        back.setOnAction(e -> root.setCenter(previousView));

        // menu button
        Label title = new Label(b.T(displayName + " Menu"));
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label itemAdded = new Label();

        VBox header = new VBox(5, back, title);
        header.setAlignment(Pos.CENTER_LEFT);

        //search bar settings
        TextField searchB = new TextField();
        searchB.setPromptText(b.T("Search"));
        searchB.setMaxWidth(250);

        FlowPane itemPane = new FlowPane();
        itemPane.setPadding(new Insets(20));
        itemPane.setHgap(20);
        itemPane.setVgap(20);
        itemPane.setAlignment(Pos.CENTER);

        DatabaseManager db = new DatabaseManager();

        // Load items
        try {
            List<Item> items = db.loadObjects(tableName);

            for (Item item : items) {
                VBox card = new VBox(5);
                card.setAlignment(Pos.CENTER);
                card.setStyle(
                    "-fx-background-color: white; "
                  + "-fx-padding: 10; "
                  + "-fx-border-color: #ddd; "
                  + "-fx-border-radius: 5; "
                  + "-fx-background-radius: 5;"
                );

                // Name
                Label nameLabel = new Label(item.getName());
                nameLabel.setStyle("-fx-font-size: 16px;");

                // Price
				Label priceLabel = new Label(b.T("%,d kr", item.getPrice()));
                priceLabel.setStyle("-fx-font-size: 14px;");

                Button plusButton = new Button("+");
                plusButton.setStyle("-fx-font-size: 14px;");
                plusButton.setOnAction(event -> {
                    cart.addItem(item);
                    itemAdded.setText(item.getName() + " added to cart!");
                    itemAdded.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");
    
                    // Fade out after 1 seconds
                    PauseTransition pause = new PauseTransition(javafx.util.Duration.seconds(1));
                    pause.setOnFinished(e -> itemAdded.setText(""));
                    pause.play();
                    System.out.println(item.getName()+ "has been added to the cart");
                });
                // Try to load image
                try {
                    Image img = new Image(getClass().getResourceAsStream("/images/" + item.getName() + ".png"));
                    if (!img.isError()) {
                        ImageView itemView = new ImageView(img);
                        itemView.setFitHeight(80);
                        itemView.setPreserveRatio(true);
                        nameLabel.setGraphic(itemView);
                    }
                } catch (Exception e) {
                    System.out.println("Image not found for: " + item.getName());
                }


                card.getChildren().addAll(nameLabel, priceLabel, plusButton );

                // Click handler
                card.setOnMouseClicked(mouseEvent -> {
                    redirectToItemPage(item.getName(), tableName, root);
                });


                allItems.add(card);
            }


            itemPane.getChildren().addAll(allItems);

        } catch (Exception e) {
            System.out.println("Error loading items: " + e.getMessage());
            e.printStackTrace();
        }

        // search button, and onClick event
        Button searchButton = new Button(b.T("Search"));
        searchButton.setOnAction(event -> {
            String searchText = searchB.getText();  // Get the search text
            // here loadObjects() from dbManager could be used to load all items in table
            // then filter it for search (like in redirect) --> replace?
            // search db with text in current table
            List<String> searchResults = db.getSearchRes(searchText, tableName);

            itemPane.getChildren().clear();

            // show results
            for (String itemName : searchResults) {
                VBox card = new VBox(5);
                card.setAlignment(Pos.CENTER);
                card.setStyle(
                    "-fx-background-color: white; "
                  + "-fx-padding: 10; "
                  + "-fx-border-color: #ddd; "
                  + "-fx-border-radius: 5; "
                  + "-fx-background-radius: 5;"
                );

            // button for result (only shows when search button pressed)
			// TODO(Thomas): Translate
            Label nameLabel = new Label(itemName);
            nameLabel.setStyle("-fx-font-size: 16px;");

            // show table name (for debug-can be removed later)
			// TODO(Thomas): Translate
            Label tableNameLabel = new Label("Table: " + tableName);  // table name
            tableNameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gray;");

            card.getChildren().addAll(nameLabel, tableNameLabel);

            card.setOnMouseClicked(mouseEvent -> {
                redirectToItemPage(itemName, tableName, root);  // load the new page
            });

            itemPane.getChildren().add(card);
          }
        });

        // listener for search to constantly update
        // with this the search button could be removed
        searchB.textProperty().addListener((obs, oldVal, newVal) -> {
            // update results
            itemPane.getChildren().setAll(
                allItems.stream()
                    .filter(card -> {
                        Label nameLabel = (Label) card.getChildren().get(0);
                        return nameLabel.getText().toLowerCase().contains(newVal.toLowerCase());
                    })
                    .toList()
            );
        });

        view.getChildren().addAll(header, searchB, searchButton, itemPane,itemAdded);
    }

    public Parent getView() {
        return view;
    }


    private void redirectToItemPage(String itemN, String tableName, BorderPane root) {
		Babel b = Babel.getInstance();

        // main container
        VBox details = new VBox(20);
        details.setPadding(new Insets(20));
        details.setAlignment(Pos.TOP_CENTER);

        // back button
        Button back = new Button(b.T("Back"));
        back.setOnAction(e -> root.setCenter(view));
        back.setStyle("-fx-font-size: 14px;");

        Label itemAdded = new Label();
        // title w item name
		// TODO(Thomas): Translate
        Label title = new Label("Details for: " + itemN);
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        try {
            // Get all items-objects (in certain table) and find needed object
            List<Item> items = new DatabaseManager().loadObjects(tableName);
            Item selectedItem = items.stream()
                .filter(item -> item.getName().equalsIgnoreCase(itemN.trim()))
                .findFirst()
                .orElse(null);

            // if the searched item is found --> set labels
            if (selectedItem != null) {
                // Convert int price to double for proper decimal formatting
                double priceAsDouble = selectedItem.getPrice();
                Label priceLabel = new Label(String.format("Price: $%.2f", priceAsDouble));
                priceLabel.setStyle("-fx-font-size: 18px;");

                Label dietRest = new Label("Diet restrictions: " + selectedItem.getDietRestriction());
                dietRest.setStyle("-fx-font-size: 18px;");

                //stock, size

                Label stockLabel = new Label("Stock: " + selectedItem.getStock());
                stockLabel.setStyle("-fx-font-size: 18px;");


                Label descrLabel = new Label("Description: " + selectedItem.getDescription());
                descrLabel.setStyle("-fx-font-size: 18px; -fx-font-family-: 'Arial';");
                descrLabel.setMaxWidth(400);
                descrLabel.setWrapText(true);

                Button addtoCartButton = new Button("Add to cart");
                addtoCartButton.setOnAction(event ->{
                     System.out.println(selectedItem + " Has been added to cart");
                    cart.addItem(selectedItem);
                    
                    itemAdded.setText(selectedItem.getName() + " added to cart!");
                    itemAdded.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");
                    itemAdded.setVisible(true);  // Make the label visible

                    
                    PauseTransition pause = new PauseTransition(javafx.util.Duration.seconds(1));
                    pause.setOnFinished(e -> itemAdded.setVisible(false));  // Hide the label after 1 seconds
                    pause.play();
                    System.out.println(selectedItem.getName() + " has been added to the cart");

                });
                
                Button gotoCartButton = new Button("Cart");
                gotoCartButton.setOnAction(event ->{
                    try {
                            // Load the FXML file
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/checkout_cart.fxml"));
                            Parent cartView = loader.load();
                            
                            // Get the controller and set the cart
                            cart_controller_class controller = loader.getController();
                            controller.setCart(cart);
                            controller.setRootAndPreviousView(root, view);
                            // Set the cart view as the center of the root
                            root.setCenter(cartView);
                        } catch (IOException e) {
                            System.out.println("Failed to load cart view: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });
                //add to cart button pic
                Image addTcImg = new Image(getClass().getResourceAsStream("/images/Bag.png"));
                ImageView imgvw = new ImageView(addTcImg);
                imgvw.setFitHeight(80);
                imgvw.setPreserveRatio(true);

                addtoCartButton.setGraphic(imgvw);

                // Try to load image of current item
                try {
                    Image img = new Image(getClass().getResourceAsStream("/images/" + itemN + ".png"));
                    if (!img.isError()) {
                        ImageView itemV = new ImageView(img);
                        itemV.setFitHeight(80);
                        itemV.setPreserveRatio(true);
                        title.setGraphic(itemV);
                    }
                } catch (Exception e) {
                    System.out.println("Image not found for: " + itemN);
                }

                details.getChildren().addAll(back, title, priceLabel, dietRest, stockLabel, descrLabel, addtoCartButton, gotoCartButton,itemAdded);
            } else {
                Label errorLabel = new Label("Item not found");
                errorLabel.setStyle("-fx-text-fill: red;");
                details.getChildren().addAll(back, title, errorLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Label errorLabel = new Label("Error loading item details");
            errorLabel.setStyle("-fx-text-fill: red;");
            details.getChildren().addAll(back, title, errorLabel);
        }

        root.setCenter(details);
    }
}