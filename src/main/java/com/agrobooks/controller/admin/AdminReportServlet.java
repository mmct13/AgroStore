package com.agrobooks.controller.admin;

import com.agrobooks.dao.PurchaseDAO;
import com.agrobooks.model.PurchaseReportItem;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/reports")
public class AdminReportServlet extends HttpServlet {

    private PurchaseDAO purchaseDAO;

    public void init() {
        purchaseDAO = new PurchaseDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer la liste (le rapport)
            List<PurchaseReportItem> reportList = purchaseDAO.getAllPurchaseReports();

            // 2. Placer dans la requête
            request.setAttribute("reportList", reportList);

            // 3. Transférer à la JSP
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/admin/list-reports.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Erreur DAO lors de la génération du rapport", e);
        }
    }
}