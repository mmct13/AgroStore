package com.agrobooks.controller;

import com.agrobooks.dao.UserDAO;
import com.agrobooks.model.User;

import com.agrobooks.utils.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import jakarta.servlet.http.Cookie;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO;

    public void init() {
        userDAO = new UserDAO();
    }

    // Affiche la page de login
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    // Traite la soumission du formulaire
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("remember-me");

        try {
            User user = userDAO.findByEmail(email);

            // --- ATTENTION SÉCURITÉ ! ---
            // On va corriger ça plus tard, mais c'est le point critique.
            if (user != null && PasswordUtil.checkPassword(password, user.getPassword())) {
                // Créer la session
                HttpSession session = request.getSession();
                session.setAttribute("user", user); // Stocke l'objet User en session

                if (rememberMe != null && rememberMe.equals("on")) {
                    // 1. Générer un token sécurisé
                    String token = UUID.randomUUID().toString();

                    // 2. Sauvegarder le token (non-hashé) en BDD
                    // (Pour une sécurité "pro", tu devrais hasher ce token en BDD aussi)
                    userDAO.setRememberMeToken(user.getId(), token);

                    // 3. Créer le cookie persistant
                    Cookie rememberCookie = new Cookie("rememberMeToken", token);
                    rememberCookie.setMaxAge(30 * 24 * 60 * 60); // 30 jours (en secondes)
                    rememberCookie.setPath(request.getContextPath()); // Accessible sur tout le site
                    // rememberCookie.setHttpOnly(true); // Recommandé pour la sécurité !

                    response.addCookie(rememberCookie);
                }

                // Rediriger en fonction du rôle
                if (user.isAdmin()) {
                    response.sendRedirect(request.getContextPath() + "/admin/books");
                } else {
                    // Rediriger vers l'accueil client (qu'on n'a pas encore fait)
                    response.sendRedirect(request.getContextPath() + "/");
                }

            } else {
                // Échec du login
                request.setAttribute("errorMessage", "Email ou mot de passe incorrect.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Erreur de base de données.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}