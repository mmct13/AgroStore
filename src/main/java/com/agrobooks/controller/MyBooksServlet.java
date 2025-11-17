package com.agrobooks.controller;

import com.agrobooks.dao.PurchaseDAO;
import com.agrobooks.model.Book;
import com.agrobooks.model.User;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/my-books")
public class MyBooksServlet extends HttpServlet {

    private PurchaseDAO purchaseDAO;

    public void init() {
        purchaseDAO = new PurchaseDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // 1. L'utilisateur doit être connecté
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            // 2. Récupérer la liste de ses livres achetés
            List<Book> myBooks = purchaseDAO.getPurchasedBooksByUser(user.getId());

            // 3. Transmettre à la JSP
            request.setAttribute("myBooksList", myBooks);

            // 4. Afficher la vue
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/client/my-books.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO", e);
        }
    }
}