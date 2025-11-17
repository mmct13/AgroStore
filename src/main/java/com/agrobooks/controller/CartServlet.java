package com.agrobooks.controller;

import com.agrobooks.dao.BookDAO;
import com.agrobooks.model.Book;
import com.agrobooks.model.Cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

import com.agrobooks.dao.ProductDAO;
import com.agrobooks.model.Product;

@WebServlet(urlPatterns = {"/cart", "/cart/add", "/cart/remove"})
public class CartServlet extends HttpServlet {

    private BookDAO bookDAO;
    private ProductDAO productDAO;

    public void init() {
        bookDAO = new BookDAO();
        productDAO = new ProductDAO();
    }

    /**
     * Récupère le panier de la session, ou en crée un nouveau.
     */
    private Cart getCartFromSession(HttpServletRequest request) {
        HttpSession session = request.getSession(true); // Crée la session si elle n'existe pas
        Cart cart = (Cart) session.getAttribute("cart");

        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    // Affiche la page du panier
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // On s'assure juste que le panier est créé en session
        getCartFromSession(request);

        // On affiche la JSP du panier
        request.getRequestDispatcher("/WEB-INF/views/client/cart.jsp").forward(request, response);
    }

    // Gère l'ajout et la suppression
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getServletPath();
        Cart cart = getCartFromSession(request);

        try {
            // --- CAS 1 : AJOUTER AU PANIER (/cart/add) ---
            if ("/cart/add".equals(action)) {

                // A. Est-ce un LIVRE ?
                if (request.getParameter("bookId") != null) {
                    int bookId = Integer.parseInt(request.getParameter("bookId"));
                    Book book = bookDAO.findBookById(bookId);
                    if (book != null) {
                        cart.addItem(book);
                    }
                }
                // B. Est-ce un PRODUIT ?
                else if (request.getParameter("productId") != null) {
                    int productId = Integer.parseInt(request.getParameter("productId"));
                    int quantity = Integer.parseInt(request.getParameter("quantity"));

                    Product product = productDAO.findById(productId);
                    if (product != null) {
                        // On vérifie si la quantité demandée est dispo
                        if (quantity <= product.getStock()) {
                            cart.addProduct(product, quantity);
                        }
                    }
                }

                // Redirection vers la page d'où l'on vient (referer) ou l'accueil
                String referer = request.getHeader("Referer");
                response.sendRedirect(referer != null ? referer : request.getContextPath() + "/");
            }

            // --- CAS 2 : RETIRER DU PANIER (/cart/remove) ---
            else if ("/cart/remove".equals(action)) {

                if (request.getParameter("bookId") != null) {
                    int bookId = Integer.parseInt(request.getParameter("bookId"));
                    cart.removeItem(bookId);
                }
                else if (request.getParameter("productId") != null) {
                    int productId = Integer.parseInt(request.getParameter("productId"));
                    cart.removeProduct(productId);
                }

                response.sendRedirect(request.getContextPath() + "/cart");
            }

        } catch (SQLException e) {
            throw new ServletException("Erreur BDD", e);
        } catch (NumberFormatException e) {
            // Ignorer les ID invalides
            response.sendRedirect(request.getContextPath() + "/");
        }
    }
}