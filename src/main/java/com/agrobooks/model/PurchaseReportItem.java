package com.agrobooks.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PurchaseReportItem {

    private Timestamp purchaseDate;
    private String userEmail;
    private String itemName;   // Remplace 'bookTitle' pour être générique
    private String type;       // "E-Book" ou "Supermarché"
    private int quantity;      // 1 pour livre, N pour produits
    private BigDecimal totalPrice;

    public PurchaseReportItem() {}

    // Getters et Setters
    public Timestamp getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Timestamp purchaseDate) { this.purchaseDate = purchaseDate; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}