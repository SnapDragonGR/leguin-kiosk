package org.example.ui;

import java.util.List;
import java.util.Map;

import org.example.Cart;
import org.example.Item;
import org.example.Modify;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


public class ModifyPageController {
    @FXML private VBox vboxItems;
    @FXML private AnchorPane main_anchor;
    @FXML private ScrollPane scroll;
    @FXML private Button final_price, back, savechanges;
    
    private Item originalItem;
    private Item workingItem;
    private Item passedItem;
    private final Modify modify = Modify.getInstance();
    private final String addelStyle = """
				-fx-background-color: #2196F3;
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-min-width: 40px;
				-fx-text-fill: white;
			""";
    private final String priceStyle = ("""
				-fx-fill: #828282;
				-fx-font-size: 16px;
			""");
    private final String quantityStyle = """
				-fx-background-color: #333333;
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-text-fill: white;
			""";
    private final String nameStyle = """
				-fx-background-color: #E5E5E5;
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-text-fill: #333333;
			""";
    private final String sectionStyle = """
				-fx-background-color:rgb(219, 211, 120);
				-fx-background-radius: 15;
				-fx-font-size: 24px;
				-fx-text-fill: #333333;
			""";
    private final String selectedStyle = """ 
                -fx-background-color: lightgreen;
                -fx-background-radius: 15;
                -fx-font-size: 24px;
                -fx-text-fill: #333333;
            """;
    private final String breadSelectStyle = """
                -fx-background-radius: 15;
                -fx-font-size: 20px;
                -fx-min-width: 100px;
                -fx-min-height: 40px;
            """;
    @FXML
    private void initialize() {
        back.setOnAction(e -> SceneManager.getInstance().goBack());
        savechanges.setOnAction(e ->{
            handleSave();
            SceneManager.getInstance().goBack();} );
        
        double leftMargin = (main_anchor.getPrefWidth() - scroll.getPrefWidth()) / 2;
        AnchorPane.setLeftAnchor(scroll, leftMargin);
    }

    public void setupItem(Item itemToModify) {
        System.out.println("Setting up modification for: " + itemToModify.getName() + 
                        " ID: " + itemToModify.ID);
        this.originalItem = CheckoutCartController.findBaseItem(itemToModify);
        
        this.workingItem = modify.copyItemStructure(originalItem);
        this.passedItem = itemToModify;
        
        if (itemToModify.ID.contains("-mod-")) {
            Map<Item, Integer> existingComponents = modify.getModifiedItems().get(itemToModify);
            if (existingComponents != null) {
                modify.getModifiedItems().get(workingItem).clear();
                existingComponents.forEach((component, count) -> {
                    modify.addComponent(workingItem, component, count);
                });
            }
        }
        
        // debug
        System.out.println("All components for " + workingItem.getName() + ":");
        Map<Item, Integer> currentComponents = modify.getModifiedItems().get(workingItem);
        if (currentComponents != null) {
            currentComponents.forEach((component, count) -> {
                System.out.println("  - " + component.getName() + ": " + count);
            });
        }
        
        loadItemsToModify();
        updateFinalPrice();
    }

    
    private void loadItemsToModify() {
        vboxItems.getChildren().clear();
        
        addSectionTitle("Current Selection");
        
        Map<Item, Integer> currentComponents = modify.getModifiedItems().get(workingItem);
        if (currentComponents != null) {
            currentComponents.forEach((component, count) -> {
                if (count > 0) {
                    addCurrentSelectedComponentRow(component, count);
                }
            });
        }
        loadBurgerModificationSections();
        
        updateFinalPrice();
    }

    private void addSectionTitle(String title) {
        Button titleBtn = createStyledButton(title, 300, sectionStyle, true);
        HBox titleRow = createHBox(10, Pos.CENTER, titleBtn);
        vboxItems.getChildren().add(titleRow);
    }


    private void addCurrentSelectedComponentRow(Item item, int quantity) {
        Button nameButton = createStyledButton(item.getName(), 300, selectedStyle, true);
        Button typeBtn = createStyledButton(item.getCategory(), 0, nameStyle, true);

        Button priceBtn = createStyledButton(item.price * quantity + " kr", 0, priceStyle, true);
        
        HBox row = createHBox(10, Pos.CENTER_LEFT, nameButton, typeBtn, priceBtn);
            vboxItems.getChildren().add(row);
        
    }

    private void addModifyRow(Item item) {
        Button nameButton = createStyledButton(item.getName(), 300, nameStyle, true);
        Button removeBtn = createStyledButton("-", 0, addelStyle, false);
        Button quantityBtn = createStyledButton(String.valueOf(modify.getItemCount(workingItem, item)), 0, quantityStyle, true);
        Button addBtn = createStyledButton("+", 0, addelStyle, false);
        Button priceBtn = createStyledButton(( item.price) + " kr", 0, priceStyle, true);
        
        setupQuantityControls(workingItem, item, removeBtn, quantityBtn, addBtn, priceBtn);
        
        HBox row = createHBox(10, Pos.CENTER_LEFT, nameButton, removeBtn, quantityBtn, addBtn, priceBtn);
        vboxItems.getChildren().add(row);
    }

    private void addBreadRow(Item item) {
        Button nameButton = createStyledButton(item.getName(), 300, nameStyle, true);
        boolean isSelected = modify.getItemCount(workingItem, item) > 0;
        String btnText = isSelected ? "Selected" : "Select";
        String btnStyle = (isSelected ? selectedStyle : "") + breadSelectStyle;
        Button selectBtn = createStyledButton(btnText, 0, btnStyle, false);
        Button priceBtn = createStyledButton(item.price + " kr", 0, priceStyle, true);
        
        selectBtn.setOnAction(e -> handleBreadSelection(item, selectBtn));
        
        HBox row = createHBox(10, Pos.CENTER_LEFT, nameButton, selectBtn, priceBtn);
        vboxItems.getChildren().add(row);
    }

  
    private void loadBurgerModificationSections() {
        String[] sections = {"bread", "meat", "vegetable", "sauce"};
        String[] titles = {"Bread Options", "Meat Options", "Vegetable Options", "Sauce Options"};
        
        for (int i = 0; i < sections.length; i++) {
            addSectionTitle(titles[i]);
            List<Item> items = modify.getBurgerOptions(sections[i]);
            for (Item item : items) {
                if (sections[i].equals("bread")) {
                    addBreadRow(item);
                } else {
                    addModifyRow(item);
                }
            }
        }
    }


       private void setupQuantityControls(Item parentItem, Item component, 
                                     Button removeBtn, Button quantityBtn, 
                                     Button addBtn, Button priceBtn) {
        addBtn.setOnAction(e ->{
            int oldCount = modify.getItemCount(parentItem, component);
            updateComponentQuantity(parentItem, component, 1, quantityBtn, priceBtn);
          int newCount = modify.getItemCount(parentItem, component);
              if (oldCount == 0 && newCount > 0) {
        loadItemsToModify();
    }} );
        removeBtn.setOnAction(e -> {
            int oldCount = modify.getItemCount(parentItem, component);
            updateComponentQuantity(parentItem, component, -1, quantityBtn, priceBtn);
            int newCount = modify.getItemCount(parentItem, component);
            if (newCount == 0 && oldCount > 0) {
                loadItemsToModify();
             }
        });
    }

    private void updateComponentQuantity(Item parentItem, Item component, int delta, 
                                        Button quantityBtn, Button priceBtn) {
        int currentCount = modify.getItemCount(parentItem, component);
        if (delta < 0 && currentCount <= 0) return;
        
        modify.addComponent(parentItem, component, delta);
        int newQuantity = modify.getItemCount(parentItem, component);
        quantityBtn.setText(String.valueOf(newQuantity));
        priceBtn.setText((newQuantity * component.price) + " kr");
        
        if (newQuantity == 0) {
            modify.removeComponent(parentItem, component);
        }
        
        updateFinalPrice();
    }
    private void handleBreadSelection(Item breadItem, Button selectBtn) {
        if (selectBtn.getText().equals("Select")) {
            // Remove existing bread
            workingItem.getComponents().stream()
                .filter(c -> c.getCategory().equals("bread"))
                .forEach(c -> modify.removeComponent(workingItem, c));
            
            modify.addComponent(workingItem, breadItem, 1);
            selectBtn.setText("Selected");
            selectBtn.setStyle(selectedStyle);
            
            // Deselect other bread buttons
            deselectOtherButtons("bread", selectBtn);
        } else {
            modify.removeComponent(workingItem, breadItem);
            selectBtn.setText("Select");
            selectBtn.setStyle("");
        }
        loadItemsToModify();
        updateFinalPrice();
    }


    private void deselectOtherButtons(String componentType, Button currentButton) {
        vboxItems.getChildren().stream()
            .filter(HBox.class::isInstance)
            .map(HBox.class::cast)
            .forEach(hbox -> {
                if (hbox.getChildren().size() >= 2) {
                    Node node = hbox.getChildren().get(1);
                    if (node instanceof Button) {
                        Button btn = (Button) node;
                        if (btn != currentButton && btn.getText().equals("Selected")) {
                            btn.setText("Select");
                            btn.setStyle("");
                        }
                    }
                }
            });
    }

    private Button createStyledButton(String text, double width, String style, boolean isMouseTransparent) {
        Button button = new Button(text);
        if (width > 0) button.setPrefWidth(width);
        if (!style.isEmpty()) button.setStyle(style);
        button.setMouseTransparent(isMouseTransparent);
        return button;
    }

    private HBox createHBox(double spacing, Pos alignment, Node... children) {
        HBox hbox = new HBox(spacing, children);
        hbox.setAlignment(alignment);
        return hbox;
    }

    private void updateFinalPrice() {
        double total = originalItem.price;

        Map<Item, Integer> baseComponents = modify.getBurgerStructures().getOrDefault(originalItem, Map.of());
        Map<Item, Integer> currentComponents = modify.getModifiedItems().getOrDefault(workingItem, Map.of());

    
        for (Map.Entry<Item, Integer> entry : baseComponents.entrySet()) {
            Item item = entry.getKey();
            int baseCount = entry.getValue();
            int currentCount = currentComponents.getOrDefault(item, 0);

            if (currentCount < baseCount) {
                total -= (baseCount - currentCount) * item.price;
            }
        }

        for (Map.Entry<Item, Integer> entry : currentComponents.entrySet()) {
            Item item = entry.getKey();
            int currentCount = entry.getValue();
            int baseCount = baseComponents.getOrDefault(item, 0);

            if (currentCount > baseCount) {
                total += (currentCount - baseCount) * item.price;
            }
        }

        workingItem.price = (int) total;
        final_price.setText("Total: " + String.format("%.2f", total) + " kr");
    }


        
    private void handleSave() {
        Cart cart = Cart.getInstance();
        boolean isModified = false;
        Map<Item, Integer> originalComponents = modify.getBurgerStructures().getOrDefault(originalItem, Map.of());
        Map<Item, Integer> currentComponents = modify.getModifiedItems().getOrDefault(workingItem, Map.of());
        
        for (Map.Entry<Item, Integer> entry : originalComponents.entrySet()) {
            Item item = entry.getKey();
            int originalCount = entry.getValue();
            int currentCount = currentComponents.getOrDefault(item, 0);
            
            if (currentCount != originalCount) {
                isModified = true;
                break;
            }
        }
        
        if (!isModified) {
            for (Item item : currentComponents.keySet()) {
                if (!originalComponents.containsKey(item)) {
                    isModified = true;
                    break;
                }
            }
        }

        if (isModified) {
            cart.add(workingItem);
            cart.remove(passedItem);
        } 
    
    }
}