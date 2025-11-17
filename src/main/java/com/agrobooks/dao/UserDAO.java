package com.agrobooks.dao;

import com.agrobooks.db.DatabaseConnection;
import com.agrobooks.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    /**
     * Trouve un utilisateur par son email.
     * C'est ce que tu utiliseras pour le LOGIN.
     */
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        User user = null;

        // Le "try-with-resources" gère la fermeture automatique de la connexion
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setId(rs.getInt("id"));
                    user.setEmail(rs.getString("email"));
                    user.setPassword(rs.getString("password")); // Le mot de passe HACHÉ
                    user.setAdmin(rs.getBoolean("isAdmin"));
                    user.setCreatedAt(rs.getTimestamp("createdAt"));
                }
            }
        }
        return user; // Retourne l'utilisateur (ou null s'il n'est pas trouvé)
    }

    /**
     * Récupère la liste de tous les utilisateurs.
     * C'est pour ton BACK-OFFICE (Besoin #3).
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, email, isAdmin, createdAt FROM users"; // Pas besoin des mots de passe ici

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setEmail(rs.getString("email"));
                user.setAdmin(rs.getBoolean("isAdmin"));
                user.setCreatedAt(rs.getTimestamp("createdAt"));
                users.add(user);
            }
        }
        return users;
    }

    /**
     * Crée un nouvel utilisateur (client).
     * Le mot de passe doit DÉJÀ être hashé avant d'appeler cette méthode.
     */
    public void createUser(User user) throws SQLException {
        // On vérifie que le mot de passe n'est pas en clair par accident
        if (!user.getPassword().startsWith("$2a$")) {
            throw new SQLException("Tentative d'insertion de mot de passe non hashé !");
        }

        String sql = "INSERT INTO users (email, password, isAdmin) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getPassword());
            stmt.setBoolean(3, user.isAdmin()); // Sera 'false'

            stmt.executeUpdate();
        }
    }
    public void setRememberMeToken(int userId, String token) throws SQLException {
        String sql = "UPDATE users SET rememberMeToken = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
    public User findByRememberMeToken(String token) throws SQLException {
        String sql = "SELECT * FROM users WHERE rememberMeToken = ?";
        User user = null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setId(rs.getInt("id"));
                    user.setEmail(rs.getString("email"));
                    user.setPassword(rs.getString("password"));
                    user.setAdmin(rs.getBoolean("isAdmin"));
                    user.setCreatedAt(rs.getTimestamp("createdAt"));
                }
            }
        }
        return user;
    }
}