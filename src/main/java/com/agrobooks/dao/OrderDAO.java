package com.agrobooks.dao;

import com.agrobooks.db.DatabaseConnection;
import com.agrobooks.model.Cart;
import com.agrobooks.model.Product;
import com.agrobooks.model.User;

import java.math.BigDecimal;
import java.sql.*;

import com.agrobooks.model.Order;
import com.agrobooks.model.OrderItem;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    /**
     * Crée une commande complète (Order + OrderItems) et met à jour le stock.
     * Utilise une transaction pour garantir l'intégrité des données.
     */
    public void createOrder(User user, Cart cart) throws SQLException {
        Connection conn = null;
        PreparedStatement stmtOrder = null;
        PreparedStatement stmtItem = null;
        ResultSet rs = null;

        try {
            // 1. Obtenir la connexion
            conn = DatabaseConnection.getConnection();

            // 2. DÉBUT DE LA TRANSACTION
            // On désactive l'enregistrement automatique pour pouvoir tout annuler (rollback) en cas d'erreur
            conn.setAutoCommit(false);

            // ---------------------------------------------------------
            // ÉTAPE A : Créer l'entrée dans la table 'orders'
            // ---------------------------------------------------------

            String sqlOrder = "INSERT INTO orders (userId, totalAmount, status) VALUES (?, ?, ?)";
            // On demande à récupérer l'ID généré (l'ID de la commande)
            stmtOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);

            // Calculer le total SEULEMENT des produits physiques
            BigDecimal productsTotal = BigDecimal.ZERO;
            for (Integer pid : cart.getProductQuantities().keySet()) {
                Product p = cart.getProductDetails().get(pid);
                int qty = cart.getProductQuantities().get(pid);
                productsTotal = productsTotal.add(p.getPrice().multiply(new BigDecimal(qty)));
            }

            stmtOrder.setInt(1, user.getId());
            stmtOrder.setBigDecimal(2, productsTotal);
            stmtOrder.setString(3, "EN_ATTENTE"); // Statut par défaut
            stmtOrder.executeUpdate();

            // Récupérer l'ID de la commande qui vient d'être créée
            rs = stmtOrder.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            } else {
                throw new SQLException("Échec de la création de la commande, aucun ID obtenu.");
            }

            // ---------------------------------------------------------
            // ÉTAPE B : Insérer les lignes (order_items) ET décrémenter le stock
            // ---------------------------------------------------------

            String sqlItem = "INSERT INTO order_items (orderId, productId, quantity, priceAtPurchase) VALUES (?, ?, ?, ?)";
            stmtItem = conn.prepareStatement(sqlItem);

            for (Integer pid : cart.getProductQuantities().keySet()) {
                Product p = cart.getProductDetails().get(pid);
                int qty = cart.getProductQuantities().get(pid);

                // 1. Décrémenter le stock (Si erreur ou stock insuffisant, une exception est levée)
                // IMPORTANT : On passe la connexion 'conn' actuelle pour rester dans la transaction
                updateStockInTransaction(conn, pid, qty);

                // 2. Préparer la ligne de commande
                stmtItem.setInt(1, orderId);
                stmtItem.setInt(2, pid);
                stmtItem.setInt(3, qty);
                stmtItem.setBigDecimal(4, p.getPrice());

                // Ajouter au "lot" (batch) pour exécuter tout d'un coup
                stmtItem.addBatch();
            }

            // Exécuter toutes les insertions de lignes
            stmtItem.executeBatch();

            // ---------------------------------------------------------
            // VALIDATION DE LA TRANSACTION
            // ---------------------------------------------------------
            conn.commit();

        } catch (SQLException e) {
            // En cas d'erreur (ex: stock insuffisant), on annule TOUT ce qui a été fait
            if (conn != null) {
                try {
                    System.err.println("Transaction annulée (Rollback) : " + e.getMessage());
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e; // On relance l'erreur pour que la Servlet puisse afficher un message
        } finally {
            // Nettoyage des ressources
            if (rs != null) try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            if (stmtItem != null) try { stmtItem.close(); } catch (SQLException e) { e.printStackTrace(); }
            if (stmtOrder != null) try { stmtOrder.close(); } catch (SQLException e) { e.printStackTrace(); }

            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Remettre en mode normal
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Méthode privée pour décrémenter le stock DANS la transaction courante.
     * Vérifie que le stock ne devient pas négatif.
     */
    private void updateStockInTransaction(Connection conn, int pid, int qty) throws SQLException {
        // La clause 'AND stock >= ?' est la sécurité atomique SQL
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, qty);
            stmt.setInt(2, pid);
            stmt.setInt(3, qty);

            int rowsUpdated = stmt.executeUpdate();

            // Si aucune ligne n'est mise à jour, cela signifie que stock < qty
            if (rowsUpdated == 0) {
                throw new SQLException("Stock insuffisant pour le produit ID: " + pid);
            }
        }
    }

    /**
     * Récupère toutes les commandes (pour la liste admin).
     */
    public List<Order> getAllOrders() throws SQLException {
        List<Order> list = new ArrayList<>();
        // On fait une JOINTURE pour récupérer l'email de l'utilisateur direct
        String sql = "SELECT o.*, u.email FROM orders o " +
                "JOIN users u ON o.userId = u.id " +
                "ORDER BY o.orderDate DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setUserId(rs.getInt("userId"));
                o.setUserEmail(rs.getString("email")); // Grâce au JOIN
                o.setTotalAmount(rs.getBigDecimal("totalAmount"));
                o.setStatus(rs.getString("status"));
                o.setOrderDate(rs.getTimestamp("orderDate"));
                list.add(o);
            }
        }
        return list;
    }

    /**
     * Récupère une commande spécifique.
     */
    public Order getOrderById(int id) throws SQLException {
        String sql = "SELECT o.*, u.email FROM orders o " +
                "JOIN users u ON o.userId = u.id WHERE o.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getInt("id"));
                    o.setUserId(rs.getInt("userId"));
                    o.setUserEmail(rs.getString("email"));
                    o.setTotalAmount(rs.getBigDecimal("totalAmount"));
                    o.setStatus(rs.getString("status"));
                    o.setOrderDate(rs.getTimestamp("orderDate"));
                    return o;
                }
            }
        }
        return null;
    }

    /**
     * Récupère le contenu (les produits) d'une commande.
     */
    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        // Jointure pour avoir le nom et l'image du produit
        String sql = "SELECT oi.*, p.name, p.imagePath FROM order_items oi " +
                "JOIN products p ON oi.productId = p.id " +
                "WHERE oi.orderId = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setPriceAtPurchase(rs.getBigDecimal("priceAtPurchase"));
                    item.setProductName(rs.getString("name"));
                    item.setProductImage(rs.getString("imagePath"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    /**
     * Met à jour le statut de la commande (ex: EN_ATTENTE -> LIVRE).
     */
    public void updateStatus(int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);
            stmt.executeUpdate();
        }
    }
}