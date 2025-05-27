package org.example.Product;

public class Product_1 {
    private int productId;
    private String productName;
    private String productSwedishName;
    private double productPrice;
    private String productDietRestriction;
    private int productStock;
    private String productDescription;
    private String productSize;
    private String productSwedishDescription;
    private boolean isKidsSize;
    private int breadId;
    // Default constructor


    public Product_1() {
        this.productId = 0;
        this.productStock = 0;
        this.productPrice = 0.0;
        this.isKidsSize = false;
        this.breadId = 0;

    }

    public Product_1(int id, String name, String swName, double price, String diet, int stock, String desc, String size, String swDesc) {
        this.productId = id;
        this.productName = name;
        this.productSwedishName = swName;
        this.productPrice = price;
        this.productDietRestriction = diet;
        this.productStock = stock;
        this.productDescription = desc;
        this.productSize = size;
        this.productSwedishDescription = swDesc;
        this.isKidsSize = false;
    }

    // Getters and Setters
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductSwedishName() {
        return productSwedishName;
    }

    public void setProductSwedishName(String productSwedishName) {
        this.productSwedishName = productSwedishName;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductDietRestriction() {
        return productDietRestriction;
    }

    public void setProductDietRestriction(String productDietRestriction) {
        this.productDietRestriction = productDietRestriction;
    }

    public int getProductStock() {
        return productStock;
    }

    public void setProductStock(int productStock) {
        this.productStock = productStock;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getProductSize() {
        return productSize;
    }

    public void setProductSize(String productSize) {
        this.productSize = productSize;
    }

    public String getProductSwedishDescription() {
        return productSwedishDescription;
    }

    public void setProductSwedishDescription(String productSwedishDescription) {
        this.productSwedishDescription = productSwedishDescription;
    }

    public void setKidsSize(boolean ans){
        this.isKidsSize = ans;
    }

    public boolean isKidsSize(){
        return isKidsSize;
    }
    public int getBreadId() {
        return breadId;
    }
    public void setBreadId(int breadId) {
        this.breadId = breadId;
    }
}

