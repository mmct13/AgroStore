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

@WebServlet("/search")
public class SearchServlet extends HttpServlet {

    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer le terme de recherche depuis l'URL (GET)
            String query = request.getParameter("query");

            if (query == null) {
                query = "";
            }

            // 2. Appeler le DAO
            List<Book> bookList = bookDAO.searchBooks(query);

            // 3. Transmettre les résultats ET le terme de recherche à la JSP
            request.setAttribute("bookList", bookList);
            request.setAttribute("searchQuery", query);

            // 4. Afficher la page de résultats
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/client/search-results.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO lors de la recherche", e);
        }
    }
}