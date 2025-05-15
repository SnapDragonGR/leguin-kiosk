package org.example;

import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import org.example.*;

public class CheckoutPageController {
    @FXML
    private VBox vboxItems;
    @FXML
    private AnchorPane main_anchor, scroll_anchor, vbox_anchor;
    @FXML
    private ScrollPane scroll;
    @FXML
    private TextField coupon_text;
    @FXML
    private Button coupon, checkout, final_price, modify, back;

    private BorderPane root;
    private Parent previousView;

    public void setRootAndPreviousView(BorderPane root, Parent previousView) {
		this.root = root;
		this.previousView = previousView;

		// Set the back button
		back.setOnAction(event -> {
			if (this.root != null && this.previousView != null) {
				root.setCenter(previousView);
			}
		});
	}

    public void loadItemsFromCart() {
        vboxItems.getChildren().clear();
        List<Item> items = Cart.getInstance().getItems();

        for (Item item : items) {
            HBox row = new HBox(10);

            Button nameButton = new Button(item.getName());
            nameButton.setPrefWidth(300);
            nameButton.setMouseTransparent(true);
            //remove an already existing item
            Button removeBtn = new Button("-");

            Button quantityBtn = new Button(String.valueOf(item.count));
            quantityBtn.setMouseTransparent(true);

            //adding an already existing item
            Button addBtn = new Button("+");
            Button priceBtn = new Button(String.valueOf(item.count * item.price));
            priceBtn.setMouseTransparent(true);
            //updates the price  of the item and the final price off all items according to the amount bought
            addBtn.setOnAction(e -> {
                quantityBtn.setText(String.valueOf(++item.count));
                priceBtn.setText(String.valueOf(item.count * item.price));
                updateFinalPrice();
            });

            //updates the price of the item and the final price off all items according to the amount bought
            removeBtn.setOnAction(e -> {
                int quantity = Integer.parseInt(quantityBtn.getText());
                if (quantity > 0) {
                    // removes an item if the quantity is 0
                    if (--item.count == 0) {
                        Cart.getInstance().getItems().remove(item);
                        loadItemsFromCart();
                    } else {
                        quantityBtn.setText(String.valueOf(item.count));
                        priceBtn.setText(String.valueOf(item.count * item.price));
                        updateFinalPrice();
					}
                }
            });

            row.getChildren().addAll(nameButton, removeBtn, quantityBtn, addBtn, priceBtn);
            vboxItems.getChildren().add(row);
        }

        updateFinalPrice();
    }

    //updates the final price every time the quantity is changed
    private void updateFinalPrice() {
        double total = 0.0;

        for (int i = 0; i < vboxItems.getChildren().size(); i++) {
            HBox row = (HBox) vboxItems.getChildren().get(i);

            Button priceBtn = (Button) row.getChildren().get(4);

            if (priceBtn != null && !priceBtn.getText().isEmpty()) {
                total += Double.parseDouble(priceBtn.getText());
            }
        }

        final_price.setText("Total: " + String.format("%.2f", total) + " kr" );

	}

    @FXML
    private void enter_coupon(ActionEvent event) {
        coupon_text.setVisible(true);
    }

    @FXML
    private void checkout(ActionEvent event) {
        System.out.println("paying");
    }

    @FXML
    private void modify(ActionEvent event) {
        System.out.println("Customer wants to modify order");
    }

    // Saves the coupon code that has been inserted in a variable
    @FXML
	private void handleCouponEnter(javafx.scene.input.KeyEvent event) {
		if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
			String couponCode = coupon_text.getText();
			coupon_text.setVisible(false);
		}
	}
}