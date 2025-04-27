package org.example.ui;

import javafx.stage.Stage;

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
}
