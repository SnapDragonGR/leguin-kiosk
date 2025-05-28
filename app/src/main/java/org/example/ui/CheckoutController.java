package org.example.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import static org.example.Babel.$;
import org.example.Cart;

import java.util.Random;

public class CheckoutController {
	@FXML private Label totalLabel;
	@FXML private Label orderLabel;
	@FXML private Label timeLabel;
	@FXML private Label thanksLabel;
	@FXML private Button cashButton;
	@FXML private Button cardButton;

	public void setCart() {
		Cart cart = Cart.getInstance();
		int total = cart.total();
		int orderNumber = new Random().nextInt(9000) + 1000;
		int estimatedTime = new Random().nextInt(10) + 5;

		totalLabel.setText($("Total: %d kr", total));
		orderLabel.setText($("Order #: %04d", orderNumber));
		timeLabel.setText($("Estimated Time: %d min", estimatedTime));
		cashButton.setText($("Cash"));
		cardButton.setText($("Card"));

		PauseTransition autoReturn = new PauseTransition(Duration.seconds(15));
		autoReturn.setOnFinished(e -> SceneManager.getInstance().goHome());

		cashButton.setOnAction(e -> {
			thanksLabel.setText($("Thank you! Please pay at the counter."));
			cart.items.clear();
			cashButton.setDisable(true);
			cardButton.setDisable(true);
			autoReturn.playFromStart();
		});

		cardButton.setOnAction(e -> {
			thanksLabel.setText($("Thank you! Follow the instructions on the terminal."));
			cart.items.clear();
			cashButton.setDisable(true);
			cardButton.setDisable(true);
			autoReturn.playFromStart();
		});
	}
}