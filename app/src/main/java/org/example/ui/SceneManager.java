package org.example.ui;

import javafx.fxml.FXMLLoader;
import javafx.stage.*;
import javafx.scene.*;

import java.io.IOException;
import java.util.ArrayList;

public class SceneManager {
    // SINGLETOOON instance
    private static SceneManager instance;

    // Stage reference
    private Stage mainStage;

    private ArrayList<String> screenHistory = new ArrayList<>();

    // Screen identifiers
    public final String WELCOME_SCREEN = "welcome";
    public final String CATEGORY_SCREEN = "category";
    public final String ITEM_SCREEN = "item";

    // Current screen name
    private String currentScreen;

    // Private constructor for DA SINGLETOOOON
    private SceneManager() {}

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
    }

    /**
     * Load the welcome page (initial screen)
     */
    public void loadWelcomePage() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/WelcomePage.fxml"));
            Parent root = loader.load();

            // Create and set the scene
            Scene scene = new Scene(root, mainStage.getWidth(), mainStage.getHeight());
            mainStage.setScene(scene);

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
    /**
    public void goToCategoryScreen() {
        try {

            // Initialize category screen
            CategoryScreen categoryScreen = new CategoryScreen();
            Parent root = categoryScreen.getView();

            // Create and set the scene
            Scene scene = new Scene(root, mainStage.getWidth(), mainStage.getHeight());
            mainStage.setScene(scene);

            // Update history
            currentScreen = CATEGORY_SCREEN;
            screenHistory.add(CATEGORY_SCREEN);
        } catch (Exception e) {
            System.err.println("Error loading category screen: " + e.getMessage());
        }
    } */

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


}
