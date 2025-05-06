package org.example.ui;

import javafx.fxml.FXMLLoader;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.layout.BorderPane;

import org.example.CategoryScreen;
import org.example.ItemScreen;

import java.io.IOException;
import java.util.ArrayList;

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

    // Private constructor for DA SINGLETOOOON
    private SceneManager() {
        mainContainer = new BorderPane();
    }

    /**
     * Get the SceneManager instance
     */
    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    /**
     * Set the main stage reference
     */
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

    /**
     * Load the welcome page (initial screen)
     */
    public void loadWelcomePage() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
            Parent root = loader.load();

            mainContainer.setCenter(root); // set the loaded page to the center of the container

            // Update history
            currentScreen = WELCOME_SCREEN;
            screenHistory.add(WELCOME_SCREEN);
        } catch (IOException e) {
            System.err.println("Error loading the screen" + e.getMessage());
        }

    }

    /**
     * Navigate to the category screen (or rather it's draft since it aint merged yet)
     */
    public void goToCategoryScreen() {
        try {

            CategoryScreen categoryScreen = new CategoryScreen(mainContainer);
            Parent root = categoryScreen.getView();

            mainContainer.setCenter(root);

            // Update history
            currentScreen = CATEGORY_SCREEN;
            screenHistory.add(CATEGORY_SCREEN);
        } catch (Exception e) {
            System.err.println("Error loading category screen: " + e.getMessage());
        }
    }

    /**
     * Navigate to item screen (also draft)
     */
    /**
    public void goToItemScreen() {
        try {

            // Initialize Item Screen
            ItemScreen itemScreen = new ItemScreen();
            Parent root = itemScreen.getView();

            // Create and set the scene
            Scene scene = new Scene(root, mainStage.getWidht(), mainStage.getHeight());
            mainStage.setScene(scene);

            // Update history
            currentScreen = ITEM_SCREEN;
            screenHistory.add(ITEM_SCREEN);
        } catch (Exception e) {
            System.err.println("Error loading item screen: " + e.getMessage());
        }
    } */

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

                /**
            case ITEM_SCREEN:
                goToItemScreen();
                break;
                */

            default:
                System.out.println("Unknown screen: " + previousScreen);
        }
    }

    public void goHome() {
        screenHistory.clear();
        loadWelcomePage();
    }

    public String getCurrentScreen() {
        return currentScreen;
    }

    /**
     * General method to set any content to the center
     * of the main container
     * @param content
     */
    public void setContent(Parent content) {
        mainContainer.setCenter(content);
    }
}
