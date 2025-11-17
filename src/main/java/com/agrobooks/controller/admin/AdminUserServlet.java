package com.agrobooks.controller.admin;

import com.agrobooks.dao.UserDAO;
import com.agrobooks.model.User;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private UserDAO userDAO;

    public void init() {
        userDAO = new UserDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer la liste des users depuis le DAO (la méthode existe déjà)
            List<User> userList = userDAO.getAllUsers();

            // 2. Placer la liste dans un attribut de la requête
            request.setAttribute("userList", userList);

            // 3. Transférer vers la nouvelle vue JSP
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/admin/list-users.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO", e);
        }
    }
}