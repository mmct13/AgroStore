package com.agrobooks.dao;

import com.agrobooks.db.DatabaseConnection;
import com.agrobooks.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Lister tous les produits
    public List<Product> getAllProducts() throws SQLException {
        List<Product> list = new ArrayList<>();

        // On filtre : WHERE isDeleted = FALSE
        String sql = "SELECT * FROM products WHERE isDeleted = FALSE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                p.setPrice(rs.getBigDecimal("price"));
                p.setStock(rs.getInt("stock"));
                p.setImagePath(rs.getString("imagePath"));
                p.setDeleted(rs.getBoolean("isDeleted")); // <-- AJOUT
                list.add(p);
            }
        }
        return list;
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Product p = new Product();
                    p.setId(rs.getInt("id"));
                    p.setName(rs.getString("name"));
                    p.setDescription(rs.getString("description"));
                    p.setPrice(rs.getBigDecimal("price"));
                    p.setStock(rs.getInt("stock"));
                    p.setImagePath(rs.getString("imagePath"));
                    return p;
                }
            }
        }
        return null;
    }

    // Mettre à jour le stock (utilisé lors de la commande)
    public void decrementStock(int productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity); // Vérification de sécurité (pas de stock négatif)

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Stock insuffisant pour le produit ID: " + productId);
            }
        }
    }

    public void createProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, description, price, stock, imagePath) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setInt(4, product.getStock()); // <-- Le champ clé !
            stmt.setString(5, product.getImagePath());

            stmt.executeUpdate();
        }
    }

    // (Tu auras besoin de deleteProduct plus tard, on peut le mettre maintenant si tu veux)
    public void deleteProduct(int id) throws SQLException {
        // Au lieu de DELETE FROM..., on archive le produit
        String sql = "UPDATE products SET isDeleted = TRUE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public void updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock = ?, imagePath = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setInt(4, product.getStock());
            stmt.setString(5, product.getImagePath());
            stmt.setInt(6, product.getId()); // Clause WHERE

            stmt.executeUpdate();
        }
    }
}