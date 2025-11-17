package com.agrobooks.controller.admin;

import com.agrobooks.dao.ProductDAO;
import com.agrobooks.model.Product;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<Product> productList = productDAO.getAllProducts();
            request.setAttribute("productList", productList);

            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/admin/list-products.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO Produits", e);
        }
    }
}