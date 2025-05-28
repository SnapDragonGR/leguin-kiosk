package org.example.ui;

import java.io.IOException;
import java.util.Objects;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import org.example.*;

public class AdminLoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

	@FXML
	private void handleBack(ActionEvent _event) {
		SceneManager.getInstance().goHome();
	}

    @FXML
    private void handleLogin(ActionEvent event) {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (LoginManager.validate(user, pass))
			SceneManager.getInstance().loadAdminPage();
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Failed");
            alert.setHeaderText(null);
            alert.setContentText("Invalid username or password");
            alert.showAndWait();
        }
    }
}