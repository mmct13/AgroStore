package com.agrobooks.controller;

import com.agrobooks.dao.ProductDAO;
import com.agrobooks.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/supermarket")
public class SupermarketServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // 1. Récupérer tous les produits
            List<Product> productList = productDAO.getAllProducts();

            // 2. Les envoyer à la vue
            request.setAttribute("productList", productList);
            request.getRequestDispatcher("/WEB-INF/views/client/supermarket.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement du supermarché", e);
        }
    }
}