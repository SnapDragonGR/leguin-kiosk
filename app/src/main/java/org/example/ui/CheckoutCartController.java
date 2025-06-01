package org.example.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.example.Babel.$;
import org.example.Cart;
import org.example.Item;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Pair;

public class CheckoutCartController {
	@FXML private VBox vboxItems;
	@FXML private Text titleText, totalPrice;
	@FXML private ScrollPane scroll;
	@FXML private Button back, home, checkout;

	private BorderPane root;
	private Parent previousView;

	private void updateTexts() {
		titleText.setText($("Order Summary"));
		back.setText($("Back"));
		home.setText($("Home"));
		checkout.setText($("Checkout"));
	}

	public void setRootAndPreviousView(BorderPane root, Parent previousView) {
		this.root = root;
		this.previousView = previousView;

		back.setOnAction(e -> {
			if (this.root != null && this.previousView != null)
				root.setCenter(previousView);
		});
	}

	public void initialize() {
		this.updateTexts();

		vboxItems.getChildren().clear();
		Cart cart = Cart.getInstance();

		List<Pair<Item, Label>> priceLabels = new ArrayList<>();
		Runnable onItemChange = () -> {
			for (var p : priceLabels)
				p.getValue().setText($("Price: %,d kr", cart.total(p.getKey())));
			checkout.setDisable(cart.emptyp());
			totalPrice.setText($("Total Price: %,d kr", cart.total()));
		};

		for (Map.Entry<Item, Integer> ent : cart.items.entrySet()) {
			Item i = ent.getKey();

			VBox row = new VBox(10);
			HBox row1 = new HBox(10);

			Button nameButton = new Button(i.getName());
			nameButton.setPrefWidth(350);
			nameButton.setMouseTransparent(true);
			nameButton.setStyle("""
				-fx-background-color: #E5E5E5;
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-text-fill: #333333;
			""");

			Button quantityBtn = new Button(String.valueOf(ent.getValue()));
			quantityBtn.setMouseTransparent(true);
			quantityBtn.setStyle("""
				-fx-background-color: #333333;
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-text-fill: white;
			""");

			Button addBtn = new Button("+");
			Button delBtn = new Button("−");
			Button modifyBtn = null;
			
			String buttonStyle = """
				-fx-background-color: #2196F3;
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-min-width: 40px;
				-fx-text-fill: white;
			""";
			addBtn.setStyle(buttonStyle);
			delBtn.setStyle(buttonStyle);
			
		
			Label price = new Label("");
			price.setStyle("""
				-fx-fill: #828282;
				-fx-font-size: 16px;
			""");
			priceLabels.add(new Pair(i, price));

			addBtn.setOnAction(e -> {
				cart.add(i);
				quantityBtn.setText($("%,d", ent.getValue()));
				onItemChange.run();
			});
			delBtn.setOnAction(e -> {
				cart.remove(i);
				quantityBtn.setText($("%,d", ent.getValue()));
				onItemChange.run();
			});
			if(i.getCategory().equals("burger")){
				modifyBtn = new Button("M");
				modifyBtn.setStyle(buttonStyle);
				modifyBtn.setOnAction(e -> {
					SceneManager.getInstance().goToModify(i);	
					
					
					
					onItemChange.run();
				});
			}	
			row1.getChildren().addAll(delBtn, nameButton, quantityBtn, addBtn, modifyBtn);
			row.getChildren().addAll(row1, price);
			vboxItems.getChildren().add(row);
		}
		onItemChange.run();
	}

	@FXML
	private void handleCheckout() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CheckoutPage.fxml"));
			Parent checkoutView = loader.load();

			((CheckoutController)loader.getController()).setCart();
			if (root != null)
				root.setCenter(checkoutView);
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
	private void handleHome() {
		SceneManager.getInstance().goHome();
	}
	public static Item findBaseItem(Item modifiedItem) {
		// If this is already a base item (no modified ID)
		if (!modifiedItem.ID.contains("-mod-")) {
			return modifiedItem;
		}
		
		// Extract the base ID (everything before "-mod-")
		String baseID = modifiedItem.ID.split("-mod-")[0];
		
		// Search through all items in the cart for a matching base item
		for (Item item : Cart.getInstance().items.keySet()) {
			if (item.ID.equals(baseID) && !item.ID.contains("-mod-")) {
				return item;
			}
		}
		
		// If no base item found, return the modified item itself
		return modifiedItem;
	}
}