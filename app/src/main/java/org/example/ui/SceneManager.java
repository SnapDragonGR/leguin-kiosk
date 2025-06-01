package org.example.ui;

import java.io.IOException;
import java.util.ArrayList;

import javafx.fxml.FXMLLoader;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.layout.BorderPane;

import org.example.*;

/**
 * Quick Guide: Using SceneManager
 *
 * Getting Started
 * 1. Get the SceneManager instance anywhere in your code:
 *     SceneManager manager = SceneManager.getInstance();
 *
 *     Basic Navigation
 *     To create new screens:
 *
 * 1. Create a new screen class (like `YourNewScreen.java`)
 * 2. Make sure it returns a `Parent` object (usually VBox or BorderPane)
 * 3. Add navigation methods
 *
 *   Navigation Commands:
 * - Go to home: `manager.goHome()`
 * - Go back: `manager.goBack()`
 * - Set custom content: `manager.setContent(yourParentNode)`
 *
 *   Example: Adding a Back Button
 *
 *   Button backButton = new Button("Back"); backButton.setOnAction(e -> SceneManager.getInstance().goBack());
 *
 *   Example: Creating a New Screen
 *
 *   public class YourNewScreen { private VBox view;  // MAIN CONTAINER
 *
 *   public YourNewScreen() {
 *     view = new VBox(10);
 *     // Add your content here
 *
 *     // Add navigation
 *     Button backButton = new Button("Back");
 *     backButton.setOnAction(e -> SceneManager.getInstance().goBack());
 *
 *     view.getChildren().add(backButton);
 * }
 *
 * public Parent getView() {
 *     return view;
 *   }
 * }
 *
 * That's it! The SceneManager will handle screen history and navigation automatically.
 */

public class SceneManager {
	// SINGLETOOON instance
	private static SceneManager instance;

	private Stage mainStage;
	private BorderPane mainContainer;

	private ArrayList<String> screenHistory = new ArrayList<>();

	// Screen identifiers
	private static final String CATEGORY_SCREEN = "category";
	private static final String ITEM_DETAILS_SCREEN = "itemDetails";
	private static final String ITEM_SCREEN = "item";
	private static final String WELCOME_SCREEN = "welcome";
	public final String MODIFY_SCREEN = "modify";
	public final String CART_SCREEN = "cart";

	// Saved fields for going back to old screens
	private String displayNameSave, tableNameSave;

	private String currentScreen = WELCOME_SCREEN;

	// Private constructor for DA SINGLETOOOON
	private SceneManager() {
		mainContainer = new BorderPane();
	}

	public static SceneManager getInstance() {
		if (instance == null) {
			instance = new SceneManager();
		}
		return instance;
	}

	public void setMainStage(Stage mainStage) {
		this.mainStage = mainStage;

		Scene mainScene = new Scene(mainContainer, mainStage.getWidth(), mainStage.getHeight());
		mainStage.setScene(mainScene);

		// dynamic resizing
		mainStage.widthProperty().addListener((obs, oldVal, newVal) -> resizeCurrentScene());
		mainStage.heightProperty().addListener((obs, oldVal, newVal) -> resizeCurrentScene());
	}

	private void resizeCurrentScene() {
		if (mainStage.getScene() != null) {
			mainStage.getScene().setRoot(mainStage.getScene().getRoot()); // force re-layout
		}
	}

	public void loadWelcomePage() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
			Parent root = loader.load();
			mainContainer.setCenter(root);

			// update history only after successful load
			updateHistory(WELCOME_SCREEN);
		} catch (IOException e) {
			System.err.println("Error loading the screen" + e.getMessage());
		}
	}

	public void loadAdminLoginPage() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AdminLogin.fxml"));
			Parent root = loader.load();
			mainContainer.setCenter(root);
			// updateHistory(ADMIN_LOGIN_SCREEN);
		} catch (IOException e) {
			System.err.println("Error loading the screen" + e.getMessage());
		}
	}

	public void loadAdminPage() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AdminMenu.fxml"));
			Parent root = loader.load();
			mainContainer.setCenter(root);
			// updateHistory(ADMIN_SCREEN);
		} catch (IOException e) {
			System.err.println("Error loading the screen" + e.getMessage());
		}
	}

	public void goToCategoryScreen() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CategoryPage.fxml"));
			Parent root = loader.load();
			mainContainer.setCenter(root);

			updateHistory(CATEGORY_SCREEN);
		} catch (Exception e) {
			System.err.println("Error loading category screen: " + e.getMessage());
		}
	}

	public void goToItemScreen(String displayName, String tableName) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ItemPage.fxml"));
			Parent root = loader.load();
			ItemPageController controller = loader.getController();
			controller.setupScreen(displayName, tableName);
			mainContainer.setCenter(root);

			displayNameSave = displayName;
			tableNameSave = tableName;
			updateHistory(ITEM_SCREEN);
		} catch (Exception e) {
			System.err.println("Error loading item screen: " + e.getMessage());
		}
	}

	public void goToItemDetails(Item item) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ItemDetailsPage.fxml"));
			Parent root = loader.load();
			ItemDetailsPageController controller = loader.getController();
			controller.setItem(item);
			mainContainer.setCenter(root);

			updateHistory(ITEM_DETAILS_SCREEN);
		} catch (Exception e) {
			System.err.println("Error loading item details screen: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public void goToCheckoutCart() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CheckoutCart.fxml"));
			Parent root = loader.load();

			CheckoutCartController c = loader.getController();
			c.setRootAndPreviousView(mainContainer, (Parent)mainContainer.getCenter());
			c.initialize();
			mainContainer.setCenter(root);
			updateHistory(CART_SCREEN);
		} catch (Exception e) {
			System.err.println("Error loading checkout cart screen: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void goToModify(Item item) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ModifyPage.fxml"));
            Parent root = loader.load();
            ModifyPageController con = loader.getController();
            con.setupItem(item);
            mainContainer.setCenter(root);
			updateHistory(MODIFY_SCREEN);
        } catch (IOException e) {
            System.err.println("Error loading modify page: " + e.getMessage());
            e.printStackTrace();
        }
    }

	private void updateHistory(String screen) {
		if (currentScreen.equals(screen))
			return;
		screenHistory.add(currentScreen);
		currentScreen = screen;
	}

	public void goBack() {
		if (screenHistory.isEmpty())
			return;

		String prev = currentScreen =
		  screenHistory.remove(screenHistory.size() - 1);

		switch (prev) {
		case WELCOME_SCREEN:
			loadWelcomePage();
			break;
		case CATEGORY_SCREEN:
			goToCategoryScreen();
			break;
		case ITEM_SCREEN:
			goToItemScreen(displayNameSave, tableNameSave);
			break;
		case CART_SCREEN:
			goToCheckoutCart();

		case ITEM_DETAILS_SCREEN:
			// TODO: Reconstruct the previous item screen state.  This would
			// require storing additional state information.  For now fallback
			// to category screen.
			System.err.println("Not implemented");
			return;
		default:
			System.err.println("Unknown screen " + prev);
			goHome();
		}
	}

	public void goHome() {
		Cart.getInstance().items.clear();
		screenHistory.clear();
		loadWelcomePage();
	}

	public void setContent(Parent content) {
		mainContainer.setCenter(content);
	}
}