package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.util.Random;

public class CheckoutController {
    @FXML private Label totalLabel;
    @FXML private Label orderLabel;
    @FXML private Label timeLabel;
    @FXML private Label thanksLabel;
    @FXML private Button cashButton;
    @FXML private Button cardButton;

    private cart cart;

    public void setCart(cart cart) {
        this.cart = cart;
        int total = cart.getTotal();  // assumes getTotal() exists
        int orderNumber = new Random().nextInt(9000) + 1000;
        int estimatedTime = new Random().nextInt(10) + 5;

        totalLabel.setText("Total: " + total + " kr");
        orderLabel.setText("Order #: " + orderNumber);
        timeLabel.setText("Estimated Time: " + estimatedTime + " min");

        cashButton.setOnAction(e -> {
            thanksLabel.setText("Thank you! Please pay at the counter.");
            cart.clear();
        });

        cardButton.setOnAction(e -> {
            thanksLabel.setText("Thank you! Follow the instructions on the terminal.");
            cart.clear();
        });
    }
}