package com.agrobooks.controller;

import com.agrobooks.dao.OrderDAO;
import com.agrobooks.dao.ProductDAO;
import com.agrobooks.dao.PurchaseDAO;
import com.agrobooks.model.Cart;
import com.agrobooks.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private PurchaseDAO purchaseDAO;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;

    @Override
    public void init() {
        purchaseDAO = new PurchaseDAO();
        productDAO = new ProductDAO(); // Utile si on veut vérifier le stock avant
        orderDAO = new OrderDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        Cart cart = (Cart) session.getAttribute("cart");

        // --- 1. Contrôles de sécurité ---

        // L'utilisateur doit être connecté
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Le panier ne doit pas être vide (ni livres, ni produits)
        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        // --- 2. Processus de "Paiement" (Hybride) ---
        try {
            boolean boughtBooks = false;
            boolean boughtProducts = false;

            // A. Gérer les Livres (si le panier en contient)
            if (!cart.getItems().isEmpty()) {
                // Enregistre l'achat pour permettre le téléchargement
                purchaseDAO.createPurchasesFromCart(cart, user.getId());
                boughtBooks = true;
            }

            // B. Gérer les Produits Physiques (si le panier en contient)
            if (!cart.getProductQuantities().isEmpty()) {
                // Crée la commande en BDD et décrémente le stock (via OrderDAO)
                orderDAO.createOrder(user, cart);
                boughtProducts = true;
            }

            // --- 3. Finalisation ---

            // Vider le panier après succès
            cart.clear();
            session.setAttribute("cart", cart); // Mettre à jour la session

            // --- 4. Redirection Intelligente ---

            if (boughtBooks) {
                // S'il a acheté des livres, on l'envoie vers ses téléchargements
                response.sendRedirect(request.getContextPath() + "/my-books");
            } else {
                // S'il n'a acheté que des produits physiques (tomates, etc.)
                // Idéalement vers une page "Mes Commandes", mais sinon vers l'accueil
                response.sendRedirect(request.getContextPath() + "/?orderSuccess=true");
            }

        } catch (SQLException e) {
            // Gestion des erreurs (ex: Stock épuisé au dernier moment)
            e.printStackTrace();
            throw new ServletException("Erreur lors du paiement/commande. " + e.getMessage(), e);
        }
    }
}