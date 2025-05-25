package org.example;

import java.util.Random;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import org.example.*;

public class CheckoutController {
	@FXML private Label totalLabel, orderLabel, timeLabel, thanksLabel;
	@FXML private Button cashButton, cardButton;

	public void setCart() {
		Cart cart = Cart.getInstance();
		int total = cart.total();
		int orderNumber = new Random().nextInt(9000) + 1000;
		int estimatedTime = new Random().nextInt(10) + 5;

		totalLabel.setText("Total: " + total + " kr");
		orderLabel.setText("Order #: " + orderNumber);
		timeLabel.setText("Estimated Time: " + estimatedTime + " min");

		cashButton.setOnAction(e -> {
			thanksLabel.setText("Thank you! Please pay at the counter.");
			cart.items.clear();
		});

		cardButton.setOnAction(e -> {
			thanksLabel.setText("Thank you! Follow the instructions on the terminal.");
			cart.items.clear();
		});
	}
}