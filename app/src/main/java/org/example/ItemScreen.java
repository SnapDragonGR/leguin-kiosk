package org.example;

//import java.awt.TextField;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

/**
 * Menu system.
 */
public class ItemScreen {
    private final VBox view;
    private final ObservableList<VBox> allItems = FXCollections.observableArrayList(); //vbox for searchB


    public ItemScreen(String displayName, String tableName, BorderPane root, Parent previousView) {
        view = new VBox(10);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);

        // back button
        Button back = new Button("← Back");
        back.setOnAction(e -> root.setCenter(previousView));

        // menu button
        Label title = new Label(displayName + " Menu");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox header = new VBox(5, back, title);
        header.setAlignment(Pos.CENTER_LEFT);

        //search bar settings
        TextField searchB = new TextField();
        searchB.setPromptText("Search");  
        searchB.setMaxWidth(250);

        FlowPane itemPane = new FlowPane();
        itemPane.setPadding(new Insets(20));
        itemPane.setHgap(20);
        itemPane.setVgap(20);
        itemPane.setAlignment(Pos.CENTER);
        
        DatabaseManager db = new DatabaseManager();

        // search button, and onClick event
        Button searchButton = new Button("Search");
        searchButton.setOnAction(event -> { 
            String searchText = searchB.getText();  // Get the search text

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

            // button for result (click on search res)
            Label nameLabel = new Label(itemName);
            nameLabel.setStyle("-fx-font-size: 16px;");

            // show table name (for debug-can be removed later)
            Label tableNameLabel = new Label("Table: " + tableName);  // table name
            tableNameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gray;");

            card.getChildren().addAll(nameLabel, tableNameLabel);
            
            card.setOnMouseClicked(mouseEvent -> {
                redirectToItemPage(itemName, root);  // load the new page
            });

            itemPane.getChildren().add(card);
          }
        });

        String sql;
        // Special case for fries since 's' at the end
        if (tableName.equals("fries")) {
            //get name and price
            sql = String.format(
                "SELECT fries_name AS name, fries_price AS price FROM fries"
            );
        } else if (tableName.endsWith("s")) {
            // Remove 's' from the end for other plural table names
            String shortenedColumnName = tableName.substring(0, tableName.length() - 1);
            sql = String.format(
                "SELECT %1$s_name AS name, %1$s_price AS price FROM %2$s",
                shortenedColumnName, tableName );
        } else {
            // For tables without 's' at the end
            sql = String.format(
                "SELECT %1$s_name AS name, %1$s_price AS price FROM %1$s",
                tableName
            );
        }

        // connect to db and get name, price
        try (Connection conn = db.getConnection();
            // get name and price
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

            // go through result
            while (rs.next()) {
                String itemName = rs.getString("name");
                BigDecimal price = rs.getBigDecimal("price");

                // box for item card
                VBox card = new VBox(5);
                card.setAlignment(Pos.CENTER);
                card.setStyle(
                    "-fx-background-color: white;"
                  + "-fx-padding: 10;"
                  + "-fx-border-color: #ddd;"
                  + "-fx-border-radius: 5;"
                  + "-fx-background-radius: 5;"
                );

                // set name
                Label nameLabel = new Label(itemName);
                nameLabel.setStyle("-fx-font-size: 16px;");

                // set price
                Label priceLabel = new Label(String.format("$%.2f", price));
                priceLabel.setStyle("-fx-font-size: 14px;");

                // add labels to ard
                card.getChildren().addAll(nameLabel, priceLabel);
                
                // onlick --> redirect to itempage
                card.setOnMouseClicked(mouseEvent -> {
                    redirectToItemPage(itemName, root);
                });

                // add to collection of all items
                allItems.add(card);
            }
            // add all item cards to item pane to display
            itemPane.getChildren().addAll(allItems);

        } catch (SQLException e) {
            e.printStackTrace();
        }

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


        view.getChildren().addAll(header, searchB, searchButton, itemPane);
    }

    public Parent getView() {
        return view;
    }

    private void redirectToItemPage(String itemN, BorderPane root) {
        // main container
        VBox details = new VBox(10);
        details.setPadding(new Insets(20));
        details.setAlignment(Pos.CENTER);

        // title w item name
        Label title = new Label("Details for: " + itemN);
        title.setStyle("-fx-font-size: 24px;");

        // back button
        Button back = new Button("← Back");
        back.setOnAction(e -> root.setCenter(view));

        details.getChildren().addAll(title, back);
        root.setCenter(details);
    }
}