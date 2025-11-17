package com.agrobooks.model;

import java.math.BigDecimal;

public class Book {
    private int id;
    private String title;
    private String author;
    private String description;
    private BigDecimal price;
    private String imagePath;
    private String filePath;

    // Constructeur vide
    public Book() {}

    // Getters et Setters pour tous les champs...
    // (Pense à importer java.math.BigDecimal)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}