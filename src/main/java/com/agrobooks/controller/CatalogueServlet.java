package com.agrobooks.controller;

import com.agrobooks.dao.BookDAO;
import com.agrobooks.model.Book;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("") // L'URL vide signifie "racine" (page d'accueil)
public class CatalogueServlet extends HttpServlet {

    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer les livres (la méthode existe déjà)
            List<Book> bookList = bookDAO.getAllBooks();

            // 2. Transmettre à la JSP
            request.setAttribute("bookList", bookList);

            // 3. Afficher la JSP client
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/client/catalogue.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO", e);
        }
    }
}