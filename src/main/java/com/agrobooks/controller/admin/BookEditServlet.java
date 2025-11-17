package com.agrobooks.controller.admin;

import com.agrobooks.dao.BookDAO;
import com.agrobooks.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.UUID;

// Gère l'affichage (/edit) et le traitement (/update)
@WebServlet(urlPatterns = {"/admin/books/edit", "/admin/books/update"})
@MultipartConfig
public class BookEditServlet extends HttpServlet {

    // (À ADAPTER) Mêmes chemins que dans BookFormServlet
    private static final String UPLOAD_DIR_IMG = "C:/agrobooks_uploads/imgs/";
    private static final String UPLOAD_DIR_FILE = "C:/agrobooks_uploads/files/";
    private static final String DB_PATH_IMG = "/uploads/imgs/";
    private static final String DB_PATH_FILE = "/uploads/files/";
    private static final String UPLOAD_DIR_BASE = "C:/agrobooks_uploads/";

    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    /**
     * Affiche le formulaire de modification pré-rempli.
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int bookId = Integer.parseInt(request.getParameter("id"));
            Book book = bookDAO.findBookById(bookId);

            if (book != null) {
                request.setAttribute("book", book);
                request.getRequestDispatcher("/WEB-INF/views/admin/edit-book.jsp")
                        .forward(request, response);
            } else {
                // Gérer le cas où le livre n'est pas trouvé
                response.sendRedirect(request.getContextPath() + "/admin/books");
            }
        } catch (Exception e) {
            throw new ServletException("Erreur lors du chargement du livre", e);
        }
    }

    /**
     * Traite la soumission du formulaire de modification.
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer tous les champs
            int bookId = Integer.parseInt(request.getParameter("bookId"));
            String title = request.getParameter("title");
            String author = request.getParameter("author"); // <-- AJOUT
            String description = request.getParameter("description");
            BigDecimal price = new BigDecimal(request.getParameter("price"));

            // Chemins des fichiers actuels (stockés dans les champs 'hidden')
            String currentImagePath = request.getParameter("currentImagePath");
            String currentFilePath = request.getParameter("currentFilePath");

            // Nouveaux fichiers uploadés (s'ils existent)
            Part imagePart = request.getPart("imageFile");
            Part bookPart = request.getPart("bookFile");

            // 2. Préparer l'objet Book pour la mise à jour
            Book bookToUpdate = bookDAO.findBookById(bookId); // On récupère l'objet
            bookToUpdate.setTitle(title);
            bookToUpdate.setDescription(description);
            bookToUpdate.setPrice(price);

            // 3. Gérer l'upload de la NOUVELLE IMAGE (si fournie)
            if (imagePart != null && imagePart.getSize() > 0) {
                // Un nouveau fichier a été uploadé
                deleteFile(currentImagePath); // Supprimer l'ancien fichier
                String newImageName = saveFile(imagePart, UPLOAD_DIR_IMG);
                bookToUpdate.setImagePath(DB_PATH_IMG + newImageName);
            } else {
                // Pas de nouveau fichier, on garde l'ancien chemin
                bookToUpdate.setImagePath(currentImagePath);
            }

            // 4. Gérer l'upload du NOUVEAU EBOOK (si fourni)
            if (bookPart != null && bookPart.getSize() > 0) {
                deleteFile(currentFilePath); // Supprimer l'ancien fichier
                String newBookName = saveFile(bookPart, UPLOAD_DIR_FILE);
                bookToUpdate.setFilePath(DB_PATH_FILE + newBookName);
            } else {
                bookToUpdate.setFilePath(currentFilePath);
            }

            // 5. Mettre à jour la BDD
            bookDAO.updateBook(bookToUpdate);

            // 6. Rediriger vers la liste
            response.sendRedirect(request.getContextPath() + "/admin/books");

        } catch (Exception e) {
            throw new ServletException("Erreur lors de la mise à jour du livre", e);
        }
    }

    // --- (Copier/coller les 2 méthodes 'helper' de l'Étape 4) ---

    /**
     * Helper pour sauvegarder un fichier uploadé sur le disque.
     */
    private String saveFile(Part part, String uploadDir) throws IOException {
        String originalFileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;
        String destination = uploadDir + uniqueFileName;
        part.write(destination);
        return uniqueFileName;
    }

    /**
     * Helper pour supprimer un fichier en utilisant le chemin RELATIF stocké en BDD.
     */
    private void deleteFile(String dbPath) {
        if (dbPath == null || dbPath.isEmpty()) return;

        // Reconstruit le chemin absolu
        String relativePath = dbPath.substring("/uploads".length());
        String absolutePath = UPLOAD_DIR_BASE + relativePath;

        try {
            Files.deleteIfExists(Paths.get(absolutePath));
        } catch (IOException e) {
            System.err.println("Échec de la suppression du fichier : " + absolutePath);
            e.printStackTrace();
        }
    }
}