package org.example.ui;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.text.Text;

import org.example.Babel;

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
        this.updateText();
    }

    public void updateText() {
		Babel b = Babel.getInstance();
        welcomeText.setText(b.T("Welcome to Le Guin’s Burgers!"));
        dineInButton.setText(b.T("Dine In"));
        takeOutButton.setText(b.T("Takeout"));
        languageSwitchButton.setText(
			b.getLanguage() == Babel.Language.EN ? "Svenska" : "English");
        copyrightText.setText(b.T("© 2025 Le Guin’s Burgers. All rights reserved."));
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
    private void handleLanguageSwitch(ActionEvent event) {
		Babel.getInstance().toggleLanguage();
		this.updateText();
    }
}