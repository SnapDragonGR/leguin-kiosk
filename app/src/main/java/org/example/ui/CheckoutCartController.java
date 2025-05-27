package org.example.ui;

import java.util.List;
import java.util.Random;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import org.example.*;
import static org.example.Babel.$;

public class CheckoutCartController {
	@FXML
	private VBox vboxItems;
	@FXML
	private ScrollPane scroll;
	@FXML
	private AnchorPane main_anchor, scroll_anchor, vbox_anchor;
	@FXML
	private TextField couponText;
	@FXML
	private Button back, cartBtn, checkout, coupon, finalPrice, modify;

	private BorderPane root;
	private Parent previousView;

	private void updateTexts() {
		back.setText($("Back"));
		coupon.setText($("Coupon"));
		cartBtn.setText($("Cart"));
		checkout.setText($("Checkout"));
		finalPrice.setText($("Final Price"));
		modify.setText($("Modify"));
	}

	public void setRootAndPreviousView(BorderPane root, Parent previousView) {
		this.root = root;
		this.previousView = previousView;

		back.setOnAction(event -> {
			if (this.root != null && this.previousView != null) {
				root.setCenter(previousView);
			}
		});

		checkout.setOnAction(e -> handleCheckout());
	}

	public void initialize() {
		this.updateTexts();
		vboxItems.getChildren().clear();
		Cart cart = Cart.getInstance();

		for (Item item : cart.items) {
			HBox row = new HBox(10);

			Button nameButton = new Button(item.getName());
			nameButton.setPrefWidth(300);
			nameButton.setMouseTransparent(true);
			nameButton.setStyle("-fx-font-size: 24px; -fx-background-color: #E5E5E5; -fx-text-fill: #333333; -fx-background-radius: 15;");

			Button quantityBtn = new Button(String.valueOf(item.count));
			quantityBtn.setMouseTransparent(true);
			quantityBtn.setStyle("-fx-font-size: 24px; -fx-background-color: #333333; -fx-text-fill: white; -fx-background-radius: 15;");

			Button addBtn = new Button("+");
			Button delBtn = new Button("−");
			String buttonStyle = "-fx-font-size: 24px; -fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 15; -fx-min-width: 40px;";
			addBtn.setStyle(buttonStyle);
			delBtn.setStyle(buttonStyle);

			addBtn.setOnAction(e -> {
				cart.add(item);
				quantityBtn.setText($("%,d", item.count));
			});
			delBtn.setOnAction(e -> {
				cart.remove(item);
				quantityBtn.setText($("%,d", item.count));
			});

			row.getChildren().addAll(delBtn, nameButton, quantityBtn, addBtn);
			vboxItems.getChildren().add(row);
		}
	}

	private void handleCheckout() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CheckoutPage.fxml"));
			Parent checkoutView = loader.load();

			CheckoutController cC = loader.getController();
			cC.setCart();

			if (root != null) {
				root.setCenter(checkoutView);
			}


		} catch (Exception e) {
			e.printStackTrace();
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Checkout Error");
			alert.setHeaderText("Failed to load checkout screen.");
			alert.setContentText(e.getMessage());
			alert.showAndWait();
		}
	}

	@FXML
	private void enterCoupon(ActionEvent event) {
		System.out.println("Coupon entered (placeholder method to avoid FXML crash).");
	}

	@FXML
	private void handleCouponEnter(javafx.scene.input.KeyEvent event) {
		// Optional: Only react when Enter is pressed
		switch (event.getCode()) {
		case ENTER:
			System.out.println("Enter key pressed in coupon field.");
			break;
		default:
			break;
		}
	}
}