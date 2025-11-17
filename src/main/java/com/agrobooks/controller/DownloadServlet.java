package com.agrobooks.controller;

import com.agrobooks.dao.BookDAO;
import com.agrobooks.dao.PurchaseDAO;
import com.agrobooks.model.Book;
import com.agrobooks.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {

    // (À ADAPTER) Chemin ABSOLU vers ton dossier d'uploads (base)
    private static final String UPLOAD_DIR_BASE = "C:/agrobooks_uploads/";

    private PurchaseDAO purchaseDAO;
    private BookDAO bookDAO;

    public void init() {
        purchaseDAO = new PurchaseDAO();
        bookDAO = new BookDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // 1. L'utilisateur doit être connecté
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Vous devez être connecté.");
            return;
        }

        try {
            int bookId = Integer.parseInt(request.getParameter("bookId"));

            // 2. (LA VÉRIFICATION SÉCURITÉ) L'utilisateur a-t-il acheté ce livre ?
            if (!purchaseDAO.checkPurchase(user.getId(), bookId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé.");
                return;
            }

            // 3. L'utilisateur a le droit, on récupère les infos du fichier
            Book book = bookDAO.findBookById(bookId);
            if (book == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Livre non trouvé.");
                return;
            }

            // 4. Reconstruire le chemin ABSOLU du fichier sur le disque
            // dbPath = "/uploads/files/fichier.pdf"
            // relativePath = "/files/fichier.pdf"
            // absolutePath = "C:/agrobooks_uploads/files/fichier.pdf"
            String dbPath = book.getFilePath();
            String relativePath = dbPath.substring("/uploads".length());
            String absolutePath = UPLOAD_DIR_BASE + relativePath;

            File file = new File(absolutePath);
            if (!file.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Fichier non trouvé sur le serveur.");
                return;
            }

            // 5. Préparer la réponse HTTP pour le streaming
            response.setContentType("application/octet-stream"); // Type MIME générique pour "fichier"
            response.setContentLength((int) file.length());

            // Extrait le nom du fichier (ex: mon-ebook.pdf)
            String fileName = file.getName().substring(file.getName().indexOf("_") + 1);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

            // 6. Streamer le fichier
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Erreur BDD", e);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de livre invalide.");
        }
    }
}