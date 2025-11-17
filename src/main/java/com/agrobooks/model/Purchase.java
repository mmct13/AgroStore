package com.agrobooks.model;

import java.sql.Timestamp;

public class Purchase {
    private int id;
    private int userId;
    private int bookId;
    private Timestamp purchaseDate;

    // Constructeur vide
    public Purchase() {}

    // Getters et Setters...

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public Timestamp getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(Timestamp purchaseDate) { this.purchaseDate = purchaseDate; }
}