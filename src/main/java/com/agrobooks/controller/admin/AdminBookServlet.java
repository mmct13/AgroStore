package com.agrobooks.controller.admin;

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

// Ce contrôleur gérera la liste des livres pour l'admin
@WebServlet("/admin/books")
public class AdminBookServlet extends HttpServlet {

    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer la liste des livres depuis le DAO
            List<Book> bookList = bookDAO.getAllBooks();

            // 2. Placer la liste dans un attribut de la requête
            request.setAttribute("bookList", bookList);

            // 3. Transférer vers la vue JSP
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/admin/list-books.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO", e);
        }
    }
}