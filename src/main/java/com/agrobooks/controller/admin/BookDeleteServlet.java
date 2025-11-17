package com.agrobooks.controller.admin;

import com.agrobooks.dao.BookDAO;
import com.agrobooks.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;

@WebServlet("/admin/books/delete")
public class BookDeleteServlet extends HttpServlet {

    // Chemin ABSOLU vers ton dossier d'uploads (LE MÊME que dans l'autre servlet)
    private static final String UPLOAD_DIR = "C:/agrobooks_uploads/";

    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int bookId = Integer.parseInt(request.getParameter("bookId"));

            // 1. (IMPORTANT) Récupérer les infos du livre AVANT de le supprimer de la BDD
            Book book = bookDAO.findBookById(bookId);

            if (book != null) {
                // 2. Supprimer les fichiers physiques du disque dur
                deleteFile(book.getImagePath());
                deleteFile(book.getFilePath());

                // 3. Supprimer l'entrée de la base de données
                bookDAO.deleteBook(bookId);
            }

        } catch (SQLException e) {
            throw new ServletException("Erreur BDD lors de la suppression", e);
        } catch (NumberFormatException e) {
            // Gérer le cas où l'ID n'est pas un nombre
            throw new ServletException("ID du livre invalide", e);
        }

        // 4. Rediriger vers la liste
        response.sendRedirect(request.getContextPath() + "/admin/books");
    }

    /**
     * Helper pour supprimer un fichier en utilisant le chemin RELATIF stocké en BDD.
     */
    private void deleteFile(String dbPath) {
        if (dbPath == null || dbPath.isEmpty()) {
            return;
        }

        // Reconstruit le chemin absolu :
        // dbPath = "/uploads/imgs/fichier.jpg"
        // -> on enlève le "/uploads" (9 caractères)
        // -> on obtient "/imgs/fichier.jpg"
        // -> on ajoute le chemin de base
        String relativePath = dbPath.substring("/uploads".length()); // -> "/imgs/fichier.jpg"
        String absolutePath = UPLOAD_DIR + relativePath;

        try {
            Files.deleteIfExists(Paths.get(absolutePath));
        } catch (IOException e) {
            System.err.println("Échec de la suppression du fichier : " + absolutePath);
            e.printStackTrace();
        }
    }
}