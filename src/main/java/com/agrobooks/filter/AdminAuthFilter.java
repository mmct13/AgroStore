package com.agrobooks.filter;

import com.agrobooks.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

// Ce filtre s'applique à TOUT ce qui est dans /admin/
@WebFilter("/admin/*")
public class AdminAuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // On récupère la session, SANS en créer une nouvelle (false)
        HttpSession session = httpRequest.getSession(false);

        User user = null;
        boolean isAdmin = false;

        if (session != null && session.getAttribute("user") != null) {
            user = (User) session.getAttribute("user");
            isAdmin = user.isAdmin();
        }

        if (isAdmin) {
            // L'utilisateur est admin, on le laisse passer
            chain.doFilter(request, response);
        } else {
            // L'utilisateur n'est pas admin (ou pas connecté)
            // On le redirige vers la page de login
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.jsp");
        }
    }
}