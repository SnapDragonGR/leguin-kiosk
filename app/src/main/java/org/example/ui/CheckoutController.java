package org.example.ui;

import java.util.Random;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

import org.example.*;
import static org.example.Babel.$;

public class CheckoutController {
	@FXML private HBox bottom;
	@FXML private Text titleText;
	@FXML private Label orderLabel, thanksLabel, timeLabel, totalLabel;
	@FXML private Button backButton, cardButton, cartButton, cashButton,
		homeButton;

	public void setCart() {
		Cart cart = Cart.getInstance();
		int total = cart.total();
		int orderNumber = new Random().nextInt(9000) + 1000;
		int estimatedTime = new Random().nextInt(10) + 5;

		backButton.setText($("Back"));
		homeButton.setText($("Home"));
		cartButton.setText($("View Cart"));

		cardButton.setText($("Card"));
		cashButton.setText($("Cash"));
		orderLabel.setText($("Order #: %04d", orderNumber));
		orderLabel.setVisible(false);
		timeLabel.setText($("Estimated Time: %d min", estimatedTime));
		titleText.setText($("Checkout"));
		totalLabel.setText($("Total: %,d kr", total));

		PauseTransition autoReturn = new PauseTransition(Duration.seconds(10));
		autoReturn.setOnFinished(e -> SceneManager.getInstance().goHome());

		Runnable onCheckout = () -> {
			bottom.setVisible(false);
			cashButton.setDisable(true);
			cardButton.setDisable(true);
			orderLabel.setVisible(true);
			autoReturn.playFromStart();
			sendOrder(orderNumber);
			for (var p : cart.items.entrySet()) {
				Item i = p.getKey();
				new DatabaseManager().setStock(i, i.stock - p.getValue());
			}
			cart.items.clear();
		};

		cashButton.setOnAction(e -> {
			thanksLabel.setText($("Thank you! Please pay at the counter."));
			onCheckout.run();
		});

		cardButton.setOnAction(e -> {
			thanksLabel.setText($("Thank you! Follow the instructions on the terminal."));
			onCheckout.run();
		});
	}

	private void sendOrder(int num) {
		Cart cart = Cart.getInstance();
		StringBuilder bob = new StringBuilder(); /* Bob the String Builder */

		bob.append("A new order has been received containing the following:\n");
		for (var p : cart.items.entrySet()) {
			bob.append(String.format(Babel.Language.EN.locale(), "- %,d × %s\n",
				p.getValue(), p.getKey().getEnglishName()));
		}

		bob.append("\nEn ny beställning har mottagits innehållande följande:\n");
		for (var p : cart.items.entrySet()) {
			bob.append(String.format(Babel.Language.SV.locale(), "- %,d × %s\n",
				p.getValue(), p.getKey().getSwedishName()));
		}

		Mailer.send(
			String.format("Order Number %04d — Ordernummer %04d", num, num),
			bob.toString());
	}

	@FXML
	public void handleCheckout() {
		SceneManager.getInstance().goToCheckoutCart();
	}

	@FXML
	public void handleHome() {
		SceneManager.getInstance().goHome();
	}

	@FXML
	private void handleBack() {
		SceneManager.getInstance().goBack();
	}
}