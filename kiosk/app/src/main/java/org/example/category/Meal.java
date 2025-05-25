package org.example.category;

import java.util.*;
import java.math.BigDecimal;

public class Meal {
    private int id;
    private String name;
    private String nameSwedish;
    private String description;
    private String descriptionSwedish;
    private BigDecimal price;
    private int stock;
    private String dietRestriction;
    private byte[] image;
    private boolean kidsSize;
    private List<MealComponent> components = new ArrayList<>();


    public Meal (){}


    public Meal(int id, String name, String nameSwedish, String description,
                String descriptionSwedish, BigDecimal price, int stock,
                String dietRestriction, byte[] image, boolean kidsSize) {
        this.id = id;
        this.name = name;
        this.nameSwedish = nameSwedish;
        this.description = description;
        this.descriptionSwedish = descriptionSwedish;
        this.price = price;
        this.stock = stock;
        this.dietRestriction = dietRestriction;
        this.image = image;
        this.kidsSize = kidsSize;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNameSwedish() {
        return nameSwedish;
    }

    public String getDescription() {
        return description;
    }

    public String getDescriptionSwedish() {
        return descriptionSwedish;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isKidsSize() {
        return kidsSize;
    }

    public byte[] getImage() {
        return image;
    }

    public int getStock() {
        return stock;
    }

    public String getDietRestriction() {
        return dietRestriction;
    }
    public List<MealComponent> getComponents() { return components; }
    public void setComponents(List<MealComponent> components) { this.components = components; }

    public void addComponent(MealComponent component) {
        this.components.add(component);
    }

    @Override
    public String toString() {
        return name;
    }
}



