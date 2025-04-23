// src/main/java/org/example/MainMenu.java
package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MainMenu {
    private final VBox view;

    public MainMenu() {
        view = new VBox(10);
        view.setPadding(new Insets(20));
        view.setAlignment(Pos.CENTER);

        Label title = new Label("Main Menu");
        title.setStyle(
            "-fx-background-color: #4285F4;"
          + "-fx-text-fill: white;"
          + "-fx-font-size: 36px;"
          + "-fx-padding: 20px;"
          + "-fx-background-radius: 10;"
        );

        DatabaseManager db = new DatabaseManager();
        Label dbStatus = new Label(db.getConnectionStatus());
        dbStatus.setStyle("-fx-font-size: 14px;");

        view.getChildren().addAll(title, dbStatus);
    }

    public Parent getView() {
        return view;
    }
}