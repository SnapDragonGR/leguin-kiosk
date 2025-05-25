package org.example.ui;

import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.text.Text;

import org.example.*;

public class WelcomePageController {
	private final Babel b = Babel.getInstance();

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

    @FXML
    public void initialize() {
        this.updateTexts();
    }

    // Makes it easier to update all texts when language's switched
    public void updateTexts() {
		languageSwitchButton.setText(b.getLanguage() == Babel.Language.EN
			? "Svenska" : "English");
        welcomeText.setText(b.T("Welcome to Le Guin’s Burgers!"));
        dineInButton.setText(b.T("Dine In"));
        takeOutButton.setText(b.T("Takeout"));
        copyrightText.setText(b.T("© 2025 Le Guin’s Burgers. All rights reserved."));
    }

    @FXML
    private void handleDineInTakeout(ActionEvent event) {
        SceneManager.getInstance().goToCategoryScreen();
    }

    @FXML
    private void handleRequestHelp(ActionEvent event) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(b.T("Help Requested"));
        alert.setHeaderText(b.T("Help Requested"));
        alert.setContentText(b.T("A staff member has been notified and will assist you shortly."));
        alert.showAndWait();

		Mailer.send(
			"Customer needs help! — Kunden behöver hjälp!",
			"A disabled customer at kiosk number 69 needs help!\n\n"
			+ "En kund med funktionsnedsättning vid kiosk nummer 69 behöver hjälp!");
    }

    @FXML
    private void handleLanguageSwitch(ActionEvent event) {
		b.toggleLanguage();
		this.updateTexts();
    }
}