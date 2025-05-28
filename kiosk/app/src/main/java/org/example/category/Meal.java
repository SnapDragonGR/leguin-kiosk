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
    private boolean kidsSize = false;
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
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setNameSwedish(String nameSwedish) {
        this.nameSwedish = nameSwedish;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDescriptionSwedish(String descriptionSwedish) {
        this.descriptionSwedish = descriptionSwedish;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setDietRestriction(String dietRestriction) {
        this.dietRestriction = dietRestriction;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    public void setKidsSize(boolean kidsSize) {
        this.kidsSize = kidsSize;
    }

    public void setComponents(List<MealComponent> components) {
        this.components = components;
    }


    @Override
    public String toString() {
        return name;
    }
}



