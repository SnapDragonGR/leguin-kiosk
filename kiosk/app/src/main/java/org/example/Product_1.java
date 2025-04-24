package org.example;

public class Product_1 {
    private final int productID;
    private  String productName;

    public Product_1(int productID, String productName) {
        this.productID = productID;
        this.productName = productName;
    }

    public int getProductId() {
        return productID;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
}

