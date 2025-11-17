package com.agrobooks.controller;

import com.agrobooks.dao.UserDAO;
import com.agrobooks.model.User;
import com.agrobooks.utils.PasswordUtil; // Notre outil de hash

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO;

    public void init() {
        userDAO = new UserDAO();
    }

    // Affiche la page d'inscription
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    // Traite l'inscription
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            // 1. Vérifier si les mots de passe correspondent
            if (!password.equals(confirmPassword)) {
                request.setAttribute("errorMessage", "Les mots de passe ne correspondent pas.");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 2. Vérifier si l'email existe déjà
            if (userDAO.findByEmail(email) != null) {
                request.setAttribute("errorMessage", "Cet email est déjà utilisé.");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 3. Hashage du mot de passe
            String hashedPassword = PasswordUtil.hashPassword(password);

            // 4. Création de l'utilisateur (non-admin par défaut)
            User newUser = new User(email, hashedPassword, false);

            // 5. Sauvegarde en BDD
            userDAO.createUser(newUser);

            // 6. Redirection vers le login
            response.sendRedirect(request.getContextPath() + "/login");

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Erreur de base de données.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }
}