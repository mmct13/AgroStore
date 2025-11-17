package com.agrobooks.filter;

import com.agrobooks.dao.UserDAO;
import com.agrobooks.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebFilter("/*") // S'applique à toutes les pages
public class RememberMeFilter implements Filter {

    private UserDAO userDAO;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpSession session = httpRequest.getSession(false); // Ne pas créer de session

        // 1. Vérifier si l'utilisateur est DÉJÀ connecté
        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(request, response); // Connecté, on ne fait rien
            return;
        }

        // 2. Pas connecté, on cherche le cookie
        Cookie[] cookies = httpRequest.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("rememberMeToken".equals(cookie.getName())) {
                    String token = cookie.getValue();
                    try {
                        // 3. Valider le token
                        User user = userDAO.findByRememberMeToken(token);
                        if (user != null) {
                            // 4. Token valide ! On recrée la session
                            session = httpRequest.getSession(true);
                            session.setAttribute("user", user);
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                    // On a trouvé le cookie, on arrête de chercher
                    break;
                }
            }
        }

        // 5. On laisse la requête continuer (soit connecté, soit pas)
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}