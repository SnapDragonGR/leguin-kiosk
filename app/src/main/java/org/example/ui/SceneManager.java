package org.example.ui;

import org.example.Item;

import javafx.fxml.FXMLLoader;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.util.ArrayList;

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
    public final String WELCOME_SCREEN = "welcome";
    public final String CATEGORY_SCREEN = "category";
    public final String ITEM_SCREEN = "item";

    private String currentScreen;
    private static final String ITEM_DETAILS_SCREEN = "itemDetails";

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
            currentScreen = WELCOME_SCREEN;
            updateHistory(WELCOME_SCREEN);
        } catch (IOException e) {
            System.err.println("Error loading the screen" + e.getMessage());
        }
    }

    public void goToCategoryScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CategoryPage.fxml"));
            Parent root = loader.load();
            mainContainer.setCenter(root);

            currentScreen = CATEGORY_SCREEN;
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

            // Update history only after successfuly loaded
            currentScreen = ITEM_SCREEN;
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

            currentScreen = ITEM_DETAILS_SCREEN; // Add this constant to your class
            updateHistory(currentScreen);
        } catch (Exception e) {
            System.err.println("Error loading item details screen: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void updateHistory(String screen) {
        // don't add if it's the same as the last screen
        if (screenHistory.isEmpty() || !screenHistory.get(screenHistory.size() - 1).equals(screen)) {
            screenHistory.add(screen);
        }
    }

    public void goBack() {
        // Do nothing if there's nowhere to go back
        if (screenHistory.size() <= 1) {
            return;
        }

        // Remove current screen from history
        screenHistory.remove(screenHistory.size() - 1);

        // Get the previous screen
        String previousScreen = screenHistory.get(screenHistory.size() - 1);

        // Navigate based on screen name
        switch (previousScreen) {
            case WELCOME_SCREEN:
                loadWelcomePage();
                break;

            case CATEGORY_SCREEN:
                goToCategoryScreen();
                break;

            case ITEM_SCREEN:
                // Reconstruct the previous item screen state
                // This would require storing additional state information
                // For now, fallback to category screen
                goToCategoryScreen();
                break;

            default:
                System.out.println("Unknown screen: " + previousScreen);
                goHome();
        }
    }

    public void goHome() {
        screenHistory.clear();
        loadWelcomePage();
    }

    public String getCurrentScreen() {
        return currentScreen;
    }

    // general method to set any content to the center of the main container
    public void setContent(Parent content) {
        mainContainer.setCenter(content);
    }
}