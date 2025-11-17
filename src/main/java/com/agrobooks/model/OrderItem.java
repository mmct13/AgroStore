package com.agrobooks.model;

import java.math.BigDecimal;

public class OrderItem {
    private int id;
    private String productName;
    private String productImage;
    private int quantity;
    private BigDecimal priceAtPurchase;

    public OrderItem() {}

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }

    // Helper pour le total de la ligne
    public BigDecimal getTotalLine() {
        return priceAtPurchase.multiply(new BigDecimal(quantity));
    }
}