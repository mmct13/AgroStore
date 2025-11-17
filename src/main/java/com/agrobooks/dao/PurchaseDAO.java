package com.agrobooks.dao;

import com.agrobooks.db.DatabaseConnection;
import com.agrobooks.model.Book;
import com.agrobooks.model.Cart;
import com.agrobooks.model.CartItem;
import com.agrobooks.model.PurchaseReportItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    /**
     * Enregistre tous les articles d'un panier comme un achat pour un utilisateur.
     * C'est le "paiement" simulé.
     */
    public void createPurchasesFromCart(Cart cart, int userId) throws SQLException {
        String sql = "INSERT INTO purchases (userId, bookId) VALUES (?, ?)";

        // On utilise une transaction pour s'assurer que TOUS les livres sont ajoutés, ou aucun.
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Début de la transaction

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (CartItem item : cart.getItems().values()) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, item.getBook().getId());
                    stmt.addBatch(); // Ajoute la requête au "lot"
                }
                stmt.executeBatch(); // Exécute toutes les requêtes d'un coup
            } catch (SQLException e) {
                conn.rollback(); // Annule la transaction en cas d'erreur
                throw e;
            }

            conn.commit(); // Valide la transaction
        }
    }

    /**
     * Récupère la liste des LIVRES qu'un utilisateur a achetés.
     * C'est pour la page "Mes Livres".
     */
    public List<Book> getPurchasedBooksByUser(int userId) throws SQLException {
        List<Book> purchasedBooks = new ArrayList<>();
        // Jointure pour récupérer les infos complètes des livres achetés
        String sql = "SELECT b.* FROM books b " +
                "JOIN purchases p ON b.id = p.bookId " +
                "WHERE p.userId = ? " +
                "GROUP BY b.id"; // Group by pour éviter les doublons si achat multiple

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getInt("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author")); // <-- AJOUTE CETTE LIGNE
                    book.setDescription(rs.getString("description"));
                    book.setPrice(rs.getBigDecimal("price"));
                    book.setImagePath(rs.getString("imagePath"));
                    book.setFilePath(rs.getString("filePath"));
                    purchasedBooks.add(book);
                }
            }
        }
        return purchasedBooks;
    }

    /**
     * Vérifie si un utilisateur a le DROIT de télécharger un livre.
     * C'est la vérification de sécurité CLÉ.
     */
    public boolean checkPurchase(int userId, int bookId) throws SQLException {
        String sql = "SELECT 1 FROM purchases WHERE userId = ? AND bookId = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // true si une ligne est trouvée, false sinon
            }
        }
    }
    /**
     * Récupère un rapport global (Livres + Produits) via une requête UNION.
     */
    public List<PurchaseReportItem> getAllPurchaseReports() throws SQLException {
        List<PurchaseReportItem> report = new ArrayList<>();

        // Requête A : Les Livres (purchases)
        // Requête B : Les Produits (orders + order_items)
        String sql =
                "SELECT p.purchaseDate, u.email, b.title AS itemName, 'E-Book' AS type, 1 AS quantity, b.price AS total " +
                        "FROM purchases p " +
                        "JOIN users u ON p.userId = u.id " +
                        "JOIN books b ON p.bookId = b.id " +

                        "UNION ALL " +

                        "SELECT o.orderDate, u.email, prod.name AS itemName, 'Supermarché' AS type, oi.quantity, (oi.quantity * oi.priceAtPurchase) AS total " +
                        "FROM order_items oi " +
                        "JOIN orders o ON oi.orderId = o.id " +
                        "JOIN users u ON o.userId = u.id " +
                        "JOIN products prod ON oi.productId = prod.id " +

                        "ORDER BY purchaseDate DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                PurchaseReportItem item = new PurchaseReportItem();
                item.setPurchaseDate(rs.getTimestamp("purchaseDate"));
                item.setUserEmail(rs.getString("email"));
                item.setItemName(rs.getString("itemName"));
                item.setType(rs.getString("type"));
                item.setQuantity(rs.getInt("quantity"));
                item.setTotalPrice(rs.getBigDecimal("total"));
                report.add(item);
            }
        }
        return report;
    }
}
