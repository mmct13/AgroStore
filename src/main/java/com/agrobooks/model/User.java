package com.agrobooks.model;

import java.sql.Timestamp;

public class User {
    private int id;
    private String email;
    private String password;
    private boolean isAdmin;
    private Timestamp createdAt;

    // Constructeur vide (très important pour les frameworks)
    public User() {}

    // Constructeur pour créer un nouvel utilisateur (l'ID sera auto-généré)
    public User(String email, String password, boolean isAdmin) {
        this.email = email;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    // Getters et Setters pour tous les champs...
    // (Tu peux les générer automatiquement dans IntelliJ : Alt + Insert -> Getters and Setters)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isAdmin() { return isAdmin; } // Note: pour boolean, le getter est "is..."
    public void setAdmin(boolean admin) { isAdmin = admin; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}