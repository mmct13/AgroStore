package com.agrobooks.controller;

import com.agrobooks.dao.UserDAO; // N'oublie pas cet import
import com.agrobooks.model.User; // N'oublie pas cet import

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie; // N'oublie pas cet import
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException; // N'oublie pas cet import

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    // --- AJOUT ---
    // On a besoin du DAO pour effacer le token
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }
    // --- FIN AJOUT ---

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false); // Récupère la session SANS en créer une

        if (session != null) {

            // --- NOUVEAU BLOC : Nettoyer le "Remember Me" ---
            User user = (User) session.getAttribute("user");
            if (user != null) {
                try {
                    // 1. Effacer le token de la BDD
                    // (La méthode vient de l'étape "Remember Me")
                    userDAO.setRememberMeToken(user.getId(), null);
                } catch (SQLException e) {
                    System.err.println("Erreur BDD lors de l'effacement du token : " + e.getMessage());
                    e.printStackTrace();
                }
            }

            // 2. Effacer le cookie du navigateur
            Cookie rememberCookie = new Cookie("rememberMeToken", null); // Crée un cookie vide...
            rememberCookie.setMaxAge(0); // ...qui expire immédiatement.
            rememberCookie.setPath(request.getContextPath()); // Doit correspondre au chemin d'origine
            response.addCookie(rememberCookie);
            // --- FIN NOUVEAU BLOC ---

            // 3. Détruire la session (maintenant que tout est propre)
            session.invalidate();
        }

        // Redirige vers la page d'accueil
        response.sendRedirect(request.getContextPath() + "/");
    }
}