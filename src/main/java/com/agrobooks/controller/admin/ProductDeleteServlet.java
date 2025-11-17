package com.agrobooks.controller.admin;

import com.agrobooks.dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/products/delete")
public class ProductDeleteServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() { productDAO = new ProductDAO(); }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            // Note: Idéalement, supprimer aussi l'image physique du disque ici (comme pour les livres)
            productDAO.deleteProduct(productId);
        } catch (SQLException e) {
            throw new ServletException("Erreur suppression", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }
}