package org.example.ui;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.example.*;
import static org.example.Babel.$;

public class AdminLoginController implements Initializable {
	@FXML private Text titleText;
	@FXML private Button backBtn, loginBtn;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @Override
    public void initialize(URL _url, ResourceBundle _rb) {
		titleText.setText($("Admin Login"));
		backBtn.setText($("Back"));
		loginBtn.setText($("Login %s", "😼"));
		usernameField.setPromptText($("Username"));
		passwordField.setPromptText($("Password"));
	}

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
			loginBtn.setDisable(true);
			PauseTransition pt = new PauseTransition(Duration.seconds(3));
			pt.setOnFinished(_e -> loginBtn.setDisable(false));
			pt.playFromStart();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle($("Login Failed"));
            alert.setHeaderText(null);
            alert.setContentText($("Invalid username or password"));
            alert.showAndWait();
        }
    }
}