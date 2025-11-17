package com.agrobooks.controller.admin;

import com.agrobooks.dao.OrderDAO;
import com.agrobooks.model.Order;
import com.agrobooks.model.OrderItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/admin/orders/details", "/admin/orders/update-status"})
public class AdminOrderDetailsServlet extends HttpServlet {

    private OrderDAO orderDAO;
    public void init() { orderDAO = new OrderDAO(); }

    // Afficher les détails
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Order order = orderDAO.getOrderById(id);
            List<OrderItem> items = orderDAO.getOrderItems(id);

            request.setAttribute("order", order);
            request.setAttribute("items", items);
            request.getRequestDispatcher("/WEB-INF/views/admin/order-details.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // Changer le statut (POST)
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("orderId"));
            String newStatus = request.getParameter("status");
            orderDAO.updateStatus(id, newStatus);

            // On recharge la page de détails
            response.sendRedirect(request.getContextPath() + "/admin/orders/details?id=" + id);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}