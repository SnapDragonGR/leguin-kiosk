package org.example.ui;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.text.Text;

public class WelcomePageController {
    @FXML
    private Button dineInButton;

    @FXML
    private Button takeOutButton;

    @FXML
    private Button languageSwitchButton;

    @FXML
    private Text welcomeText;

    @FXML
    private Text copyrightText;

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
        // Commented out since Muhammads part aint merged yet
        // SceneManager.getInstance().goToCategoryScreen();
    }

    @FXML
    private void handleTakeout(ActionEvent event) {
        // Leads to category screen as well, but gotta make it look different
        // at the checkout somehow

        // SceneManager.getInstance().goToCategoryScreen();
    }

    @FXML
    private void handleLanguageSwtich(ActionEvent event) {
        // Replace with LanguageManager calls later
        System.out.println("Language switch button clicked - waiting for LanguageManager implementation");

        // Later, this will toggle language and update texts:
        // LanguageManager.getInstance().toggleLanguage();
        // updateTexts();
    }
}
