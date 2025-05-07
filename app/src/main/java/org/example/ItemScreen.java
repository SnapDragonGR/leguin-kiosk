package org.example;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class ItemScreen {
    private final VBox view;
    private final ObservableList<VBox> allItems = FXCollections.observableArrayList();
    private final String tableName;
    private final DatabaseManager db = new DatabaseManager();

    public ItemScreen(String displayName, String tableName, BorderPane root, Parent previousView) {
        this.tableName = tableName;

        view = new VBox(10);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);

        // ← Back
        Button back = new Button("← Back");
        back.setOnAction(e -> root.setCenter(previousView));

        // Title
        Label title = new Label(displayName + " Menu");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox header = new VBox(5, back, title);
        header.setAlignment(Pos.CENTER_LEFT);

        // Search
        TextField searchB = new TextField();
        searchB.setPromptText("Search");
        searchB.setMaxWidth(250);
        Button searchButton = new Button("Search");

        FlowPane itemPane = new FlowPane();
        itemPane.setPadding(new Insets(20));
        itemPane.setHgap(20);
        itemPane.setVgap(20);
        itemPane.setAlignment(Pos.CENTER);

        // Load all items initially
        loadAllItems(itemPane, root);
        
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
                Label priceLabel = new Label(String.format("$%.2f", (double)item.getPrice()));
                priceLabel.setStyle("-fx-font-size: 14px;");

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


                card.getChildren().addAll(nameLabel, priceLabel);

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
        Button searchButton = new Button("Search");
        searchButton.setOnAction(event -> { 
            String searchText = searchB.getText();  // Get the search text

            // here loadObjects() from dbManager could be used to load all items in table
            // then filter it for search (like in redirect) --> replace?
            // search db with text in current table
            List<String> searchResults = db.getSearchRes(searchText, tableName);

        // Search handling
        searchButton.setOnAction(evt -> {
            String term = searchB.getText();
            List<String> results = db.getSearchRes(term, tableName);
            itemPane.getChildren().clear();
            for (String name : results) {
                itemPane.getChildren().add(createItemCard(name, root));
            }
        });

        searchB.textProperty().addListener((obs, o, n) -> {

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
            Label nameLabel = new Label(itemName);
            nameLabel.setStyle("-fx-font-size: 16px;");

            // show table name (for debug-can be removed later)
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
                        Label lbl = (Label) card.getChildren().get(1);
                        return lbl.getText().toLowerCase().contains(n.toLowerCase());
                    })
                    .toList()
            );
        });

        view.getChildren().addAll(header, searchB, searchButton, itemPane);
    }

    public Parent getView() {
        return view;
    }

    private void loadAllItems(FlowPane pane, BorderPane root) {
        String col = columnPrefix();
        String sql = String.format(
            "SELECT %1$s_name AS name, %1$s_price AS price, %1$s_image AS image "
          + "FROM %2$s",
            col, tableName
        );

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String name  = rs.getString("name");
                BigDecimal price = rs.getBigDecimal("price");
                String imgPath   = rs.getString("image");

                VBox card = buildCard(name, price, imgPath, root);
                allItems.add(card);
            }
            pane.getChildren().addAll(allItems);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private VBox buildCard(String name, BigDecimal price, String imgPath, BorderPane root) {
        ImageView iv = new ImageView(loadImage(imgPath));
        iv.setFitWidth(100);
        iv.setFitHeight(100);

        Label nameLbl  = new Label(name);
        nameLbl.setStyle("-fx-font-size: 16px;");

        Label priceLbl = new Label(String.format("$%.2f", price));
        priceLbl.setStyle("-fx-font-size: 14px;");

        VBox card = new VBox(5, iv, nameLbl, priceLbl);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: white;"
          + "-fx-padding: 10;"
          + "-fx-border-color: #ddd;"
          + "-fx-border-radius: 5;"
          + "-fx-background-radius: 5;"
        );
        card.setOnMouseClicked(e -> showDetails(name, root));
        return card;
    }

    private VBox createItemCard(String itemName, BorderPane root) {
        // fetch price+image for this single item
        String col = columnPrefix();
        String sql = String.format(
            "SELECT %1$s_price AS price, %1$s_image AS image "
          + "FROM %2$s "
          + "WHERE %1$s_name = ?",
            col, tableName
        );
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal price = rs.getBigDecimal("price");
                    String imgPath  = rs.getString("image");
                    return buildCard(itemName, price, imgPath, root);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new VBox(new Label(itemName));
    }

    private void showDetails(String itemName, BorderPane root) {
        VBox details = new VBox(10);
        details.setPadding(new Insets(20));
        details.setAlignment(Pos.TOP_CENTER);
    
    // add to cart
    //TODO either optimize db, or do queries to get accurate details
    private void redirectToItemPage(String itemN, String tableName, BorderPane root) {
        // main container
        VBox details = new VBox(20);
        details.setPadding(new Insets(20));
        details.setAlignment(Pos.TOP_CENTER);

        // back button
        Button back = new Button("← Back");
        back.setOnAction(e -> root.setCenter(view));
        back.setStyle("-fx-font-size: 14px;");

        // title w item name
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

                Label descrLabel = new Label("Description: " + selectedItem.getDescription());
                descrLabel.setStyle("-fx-font-size: 18px; -fx-font-family-: 'Arial';");
                descrLabel.setMaxWidth(400);
                descrLabel.setWrapText(true);
                
                Button addtoCartButton = new Button("Add to cart");
                addtoCartButton.setOnAction(event ->{ 
                    System.out.println(selectedItem + " Has been added to cart");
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

                details.getChildren().addAll(back, title, priceLabel, dietRest, descrLabel, addtoCartButton);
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

        Label title = new Label(itemName);
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        String col = columnPrefix();
        String sql = String.format(
            "SELECT %1$s_image AS image, %1$s_price AS price, %1$s_description AS description "
          + "FROM %2$s WHERE %1$s_name = ?",
            col, tableName
        );

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ImageView iv = new ImageView(loadImage(rs.getString("image")));
                    iv.setFitWidth(200);
                    iv.setFitHeight(200);

                    Label priceLbl = new Label(String.format("$%.2f", rs.getBigDecimal("price")));
                    priceLbl.setStyle("-fx-font-size: 18px;");

                    Label descLbl = new Label(rs.getString("description"));
                    descLbl.setWrapText(true);
                    descLbl.setMaxWidth(400);

                    details.getChildren().addAll(back, title, iv, priceLbl, descLbl);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        root.setCenter(details);
    }

    private String columnPrefix() {
        if (tableName.equals("fries")) return "fries";
        if (tableName.endsWith("s"))    return tableName.substring(0, tableName.length() - 1);
        return tableName;
    }

    private Image loadImage(String path) {
        try {
            return new Image(getClass().getResourceAsStream(path));
        } catch (Exception e) {
            System.err.println("Could not load image: " + path);
            return new Image("data:image/png;base64,"
              + "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGMA"
              + "AQAABQABDQottAAAAABJRU5ErkJggg==");
        }
    }
}