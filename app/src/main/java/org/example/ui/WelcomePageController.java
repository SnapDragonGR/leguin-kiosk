package org.example.ui;

import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.media.*;
import javafx.scene.text.Text;

import org.example.*;
import static org.example.Babel.$;

public class WelcomePageController {
	@FXML private Text copyrightText, sloganText, welcomeText;
	@FXML private Button adminLogin, dineInButton, helpButton,
		languageSwitchButton, takeOutButton;

	@FXML
	public void initialize() {
		this.updateTexts();
	}

	public void updateTexts() {
		languageSwitchButton.setText(Babel.language().other().toString());
		sloganText.setText($("We don’t compete, we complete!"));
		copyrightText.setText($("© 2025 Le Guin’s Burgers. All rights reserved."));
		dineInButton.setText($("Dine In"));
		takeOutButton.setText($("Takeout"));
		welcomeText.setText($("Welcome to Le Guin’s Burgers!"));
		adminLogin.setText($("Admin"));
	}

	@FXML
	private void handleDineInTakeout(ActionEvent event) {
		SceneManager.getInstance().goToCategoryScreen();
	}

	@FXML
	private void handleRequestHelp(ActionEvent event) {
		try {
			String uri = getClass()
				.getResource("/audio/hemglassbilen.wav")
				.toExternalForm();
			new AudioClip(uri).play();
		} catch (Exception e) {
			System.err.println("Error playing audio: " + e.getMessage());
		}

		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle($("Help Requested"));
		alert.setHeaderText($("Help Requested"));
		alert.setContentText($("A staff member has been notified and will assist you shortly."));
		alert.showAndWait();

		Mailer.send(
			"Customer needs help! — Kunden behöver hjälp!",
			"A disabled customer at kiosk number 69 needs help!\n\n"
			+ "En kund med funktionsnedsättning vid kiosk nummer 69 behöver hjälp!");
	}

	@FXML
	private void handleAdminLogin(ActionEvent _event) {
		SceneManager.getInstance().loadAdminLoginPage();
	}

	@FXML
	private void handleLanguageSwitch(ActionEvent event) {
		Babel.toggle();
		this.updateTexts();
	}
}