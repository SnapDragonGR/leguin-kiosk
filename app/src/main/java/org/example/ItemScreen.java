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


public class ItemScreen {
    private final VBox view;
    private final ObservableList<VBox> allItems = FXCollections.observableArrayList(); //vbox for searchB


    public ItemScreen(String displayName, String tableName, BorderPane root, Parent previousView) {
        view = new VBox(10);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.TOP_CENTER);

        Button back = new Button("← Back");
        back.setOnAction(e -> root.setCenter(previousView));

        Label title = new Label(displayName + " Menu");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox header = new VBox(5, back, title);
        header.setAlignment(Pos.CENTER_LEFT);

        TextField searchB = new TextField();
        searchB.setPromptText("Search");  //search bar settings
        searchB.setMaxWidth(250);

        FlowPane itemPane = new FlowPane();
        itemPane.setPadding(new Insets(20));
        itemPane.setHgap(20);
        itemPane.setVgap(20);
        itemPane.setAlignment(Pos.CENTER);
        
        DatabaseManager db = new DatabaseManager();


        Button searchButton = new Button("Search");
        searchButton.setOnAction(event -> { 
            String searchText = searchB.getText();  // Get the search text

            List<String> searchResults = db.getSearchRes(searchText, tableName);

            itemPane.getChildren().clear();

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

            Label nameLabel = new Label(itemName);
            nameLabel.setStyle("-fx-font-size: 16px;");

            Label tableNameLabel = new Label("Table: " + tableName);  // table name
            tableNameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gray;");

            //Label priceLabel = new Label("N%A");
            //priceLabel.setStyle("-fx-font-size: 14px;");

            card.getChildren().addAll(nameLabel, tableNameLabel);
            
            card.setOnMouseClicked(mouseEvent -> {
                redirectToItemPage(itemName, root);  // load the new page
            });

            itemPane.getChildren().add(card);
          }
        });

        String sql;
        if (tableName.equals("fries")) {
            // Special case for fries since column names keep the 's'
            sql = String.format(
                "SELECT fries_name AS name, fries_price AS price FROM fries"
            );
        } else if (tableName.endsWith("s")) {
            // Remove 's' from the end for other plural table names
            String columnPrefix = tableName.substring(0, tableName.length() - 1);
            sql = String.format(
                "SELECT %1$s_name AS name, %1$s_price AS price FROM %2$s",
                columnPrefix, tableName
            );
        } else {
            // For tables without 's' at the end
            sql = String.format(
                "SELECT %1$s_name AS name, %1$s_price AS price FROM %1$s",
                tableName
            );
        }

        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String itemName = rs.getString("name");
                BigDecimal price = rs.getBigDecimal("price");

                VBox card = new VBox(5);
                card.setAlignment(Pos.CENTER);
                card.setStyle(
                    "-fx-background-color: white;"
                  + "-fx-padding: 10;"
                  + "-fx-border-color: #ddd;"
                  + "-fx-border-radius: 5;"
                  + "-fx-background-radius: 5;"
                );

                Label nameLabel = new Label(itemName);
                nameLabel.setStyle("-fx-font-size: 16px;");

                Label priceLabel = new Label(String.format("$%.2f", price));
                priceLabel.setStyle("-fx-font-size: 14px;");

                card.getChildren().addAll(nameLabel, priceLabel);
                
                card.setOnMouseClicked(mouseEvent -> {
                    redirectToItemPage(itemName, root);
                });

                allItems.add(card);
            }
            itemPane.getChildren().addAll(allItems);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        searchB.textProperty().addListener((obs, oldVal, newVal) -> {   // searchbar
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
        VBox details = new VBox(10);
        details.setPadding(new Insets(20));
        details.setAlignment(Pos.CENTER);

        Label title = new Label("Details for: " + itemN);
        title.setStyle("-fx-font-size: 24px;");

        Button back = new Button("← Back");
        back.setOnAction(e -> root.setCenter(view));

        details.getChildren().addAll(title, back);
        root.setCenter(details);
    }
}