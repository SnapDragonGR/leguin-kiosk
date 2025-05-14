package org.example.ui;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.text.Text;

public class WelcomePageController {
    @FXML
    private Button dineInButton;

    @FXML
    private Button takeOutButton;

    @FXML
    private Button languageSwitchButton;

    @FXML
    private Button helpButton;

    @FXML
    private Text welcomeText;

    @FXML
    private Text copyrightText;

    // flag
    private boolean isDineIn = true;

    @FXML
    public void initialize() {
        // Set initial English Text
        // This will be replaced with Thomas' LanguageManager calls later
        updateTexts();
    }

    // Makes it easier to update all texts when language's switched
    public void updateTexts() {
        welcomeText.setText("Welcome to Le Guin's Burgers!");
        dineInButton.setText("Dine In");
        takeOutButton.setText("Takeout");
        languageSwitchButton.setText("Svenska"); // Text to switch TO
        copyrightText.setText("© 2025 Le Guin's Burgers. All rights reserved.");
    }

    @FXML
    private void handleDineIn(ActionEvent event) {
        isDineIn = true;
        SceneManager.getInstance().goToCategoryScreen();
    }

    @FXML
    private void handleTakeout(ActionEvent event) {
        isDineIn = false;
        SceneManager.getInstance().goToCategoryScreen();
    }

    @FXML
    private void handleRequestHelp(ActionEvent event) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Help Requested");
        alert.setHeaderText("Assistance Requested");
        alert.setContentText("A staff member has been notified and will assist you shortly.");
        alert.showAndWait();

        System.out.println("Assistance requested by customer at " + java.time.LocalTime.now());
    }

    @FXML
    private void handleLanguageSwitch(ActionEvent event) {
        // Replace with LanguageManager calls later
        System.out.println("Language switch button clicked - waiting for LanguageManager implementation");

        // Later, this will toggle language and update texts:
        // LanguageManager.getInstance().toggleLanguage();
        // updateTexts();
    }

    public boolean isDineIn() {
        return isDineIn;
    }
}
