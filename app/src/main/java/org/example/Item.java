package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class Item {
    private String ID;
    private String name;
    private String swedishName;
    private String description;
    private String swedishDescription;
    private int price;
    private String dietRestriction;
    private int stock;
    private String size;
    private int count;


    public Item(String nID, String nName, String nSwedishName, String nDescription, 
                String nSwedishDescription, int nPrice, String nDietRestriction, 
                int nStock, String nSize, int nCount) {
        setID(nID);
        setName(nName);
        setSwedishName(nSwedishName);
        setDescription(nDescription);
        setSwedishDescription(nSwedishDescription);
        setPrice(nPrice);
        setDietRestriction(nDietRestriction);
        setStock(nStock);
        setSize(nSize);
        setCount(nCount);
    }

    public static List<Item> loadItems() {
        List<String> tables = new ArrayList<>(Arrays.asList("burgers", "drinks", "fries", "meal", "nuggets", "sauce"));
        List<Item> allItems = new ArrayList<>();
        DatabaseManager db = new DatabaseManager();
        
        for (String table : tables) {
            List<Item> tableItems = db.loadObjects(table);
            allItems.addAll(tableItems);
        }
        
        return allItems;
    }

    // #regionregion set-get

    // ID
    private void setID(String nID) {
        this.ID = nID;
    }

    public String getID() {
        return ID;
    }

    // Name
    private void setName(String nName) {
        this.name = nName;
    }

    public String getName() {
        return name;
    }

    // Swedish Name
    private void setSwedishName(String nSwedishName) {
        this.swedishName = nSwedishName;
    }

    public String getSwedishName() {
        return swedishName;
    }

    // Description
    private void setDescription(String nDescription) {
        this.description = nDescription;
    }

    public String getDescription() {
        return description;
    }

    // Swedish Description
    private void setSwedishDescription(String nSwedishDescription) {
        this.swedishDescription = nSwedishDescription;
    }

    public String getSwedishDescription() {
        return swedishDescription;
    }

    // Price
    private void setPrice(int nPrice) {
        this.price = nPrice;
    }

    public int getPrice() {
        return price;
    }

    // Diet Restriction
    private void setDietRestriction(String nDietRestriction) {
        this.dietRestriction = nDietRestriction;
    }

    public String getDietRestriction() {
        return dietRestriction;
    }

    // Stock
    private void setStock(int nStock) {
        this.stock = nStock;
    }

    public int getStock() {
        return stock;
    }

    // Size
    private void setSize(String nSize) {
        this.size = nSize;
    }

    public String getSize() {
        return size;
    }

    // Count
    private void setCount(int nCount) {
        this.count = nCount;
    }

    public int getCount() {
        return count;
    }

    //#endregion

    @Override
    public String toString() {
        return name;
    }
}
