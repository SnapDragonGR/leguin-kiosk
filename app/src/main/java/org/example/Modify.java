package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Modify {
    private static Modify instance = null;
    
    private final Map<Item, Map<Item, Integer>> burgerStructures;
    private  Map<Item, Map<Item, Integer>> modifiedItems = new HashMap<>();
    private final List<String> table_options= List.of("dessert", "drink", "fries", "meat", "nugget", "sauce","vegetable", "bread");
    private final List<Item> modifyOptions;
    private final DatabaseManager db;
    
    Cart cart = Cart.getInstance();

    private Modify() {
        db = new DatabaseManager();
        burgerStructures = db.loadBurgerStructureOptions();
        modifyOptions = Item.loadModifyOptions(table_options);
        modifiedItems = db.loadBurgerStructureOptions();

    }

    public static Modify getInstance() {
        if (instance == null) {
            instance = new Modify();
        }
        return instance;
    }

 public Item copyItemStructure(Item item) {
    Map<Item, Map<Item, Integer>> structure = burgerStructures;
        Item baseItem = structure.keySet().stream()
        .filter(i -> i.equals(item))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Item not found in structures"));
    
    
    String newID = baseItem.ID + "-mod-" + System.currentTimeMillis();
    Item copy = new Item(
        newID,
        baseItem.getEnglishName() + " (Modified)",
        baseItem.getSwedishName() + " (Ändrad)",
        baseItem.getEnglishDescription(),
        baseItem.getSwedishDescription(),
        baseItem.price,
        baseItem.dietRestriction,
        baseItem.stock,
        baseItem.getCategory()
    );
    
    
    Map<Item, Integer> componentsToCopy = structure.get(baseItem);
    if (componentsToCopy != null) {
        Map<Item, Integer> newComponents = new HashMap<>();
        for (Map.Entry<Item, Integer> entry : componentsToCopy.entrySet()) {
            Item actualComponent = modifyOptions.stream()
                .filter(c -> c.equals(entry.getKey()))
                .findFirst()
                .orElse(entry.getKey());
            newComponents.put(actualComponent, entry.getValue());
        }
        modifiedItems.put(copy, newComponents);
    } else {
        modifiedItems.put(copy, new HashMap<>());
    }
    
    return copy;
}
    public void addComponent(Item modifiedItem, Item component, int count) {
        if (!modifiedItems.containsKey(modifiedItem)) {
            modifiedItems.put(modifiedItem, new HashMap<>());
        }
        
        Map<Item, Integer> components = modifiedItems.get(modifiedItem);
        components.merge(component, count, Integer::sum);
        
        
        if (components.get(component) <= 0) {
            components.remove(component);
        }
    }
    public void removeComponent(Item modifiedItem, Item component) {
        if (modifiedItems.containsKey(modifiedItem)){
            modifiedItems.get(modifiedItem).remove(component);
        }
            }
    
   
    
    public List<Item> getAvailableOptionsBurger(String itemType) {
        List<Item> availableOptions = new ArrayList<>();
        
        for (Item item : modifyOptions) {
            if (item.getCategory().equals(itemType)) {
                availableOptions.add(item);
            }
        }
        
        return availableOptions;
    }
    
    public List<Item> getBurgerOptions(String itemType) {
        switch(itemType) {
            case "bread":
            case "meat":
            case "vegetable":
            case "sauce":
                return getAvailableOptionsBurger(itemType);
            default:
                return new ArrayList<>();
        }
    }

   

    public Map<Item, Map<Item, Integer>> getBurgerStructures() {
        return new HashMap<>(burgerStructures);
    }

   
    public Map<Item, Map<Item, Integer>> getModifiedItems() {
        return Collections.unmodifiableMap(modifiedItems);
    }
    public int getItemCount(Item parentItem, Item component) {
        if (!modifiedItems.containsKey(parentItem)) {
            return 0;
        }
        Map<Item, Integer> componentMap = modifiedItems.get(parentItem);
        if (componentMap == null) {
            return 0;
        }
        return componentMap.getOrDefault(component, 0);
    }
    public List<Item> getModifyOptions(){
        return modifyOptions;
    }
    
    

}

