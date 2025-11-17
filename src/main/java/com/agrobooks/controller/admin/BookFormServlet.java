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
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.UUID;

// Annotation @WebServlet pour gérer 2 URLs : afficher le formulaire (/new) et le traiter (/create)
@WebServlet(urlPatterns = {"/admin/books/new", "/admin/books/create"})
// Annotation INDISPENSABLE pour l'upload de fichiers
@MultipartConfig
public class BookFormServlet extends HttpServlet {

    // Chemin ABSOLU vers ton dossier d'uploads (À ADAPTER !)
    private static final String UPLOAD_DIR_IMG = "C:/agrobooks_uploads/imgs/";
    private static final String UPLOAD_DIR_FILE = "C:/agrobooks_uploads/files/";

    // Chemin RELATIF que l'on stockera en BDD
    private static final String DB_PATH_IMG = "/uploads/imgs/";
    private static final String DB_PATH_FILE = "/uploads/files/";

    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    /**
     * Affiche la page du formulaire d'ajout
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Si l'URL est /new, on affiche le formulaire
        if (request.getServletPath().equals("/admin/books/new")) {
            request.getRequestDispatcher("/WEB-INF/views/admin/add-book.jsp")
                    .forward(request, response);
        }
    }

    /**
     * Traite la soumission du formulaire (création du livre)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // On ne traite que l'URL /create
        if (request.getServletPath().equals("/admin/books/create")) {
            try {
                // 1. Récupérer les champs texte
                String title = request.getParameter("title");
                String author = request.getParameter("author"); // <-- AJOUT
                String description = request.getParameter("description");
                BigDecimal price = new BigDecimal(request.getParameter("price"));

                // 2. Récupérer les fichiers
                Part imagePart = request.getPart("imageFile");
                Part bookPart = request.getPart("bookFile");

                // 3. Sauvegarder les fichiers et récupérer leurs noms
                String imageFileName = saveFile(imagePart, UPLOAD_DIR_IMG);
                String bookFileName = saveFile(bookPart, UPLOAD_DIR_FILE);

                // 4. Créer l'objet Book
                Book newBook = new Book();
                newBook.setTitle(title);
                newBook.setDescription(description);
                newBook.setPrice(price);
                newBook.setImagePath(DB_PATH_IMG + imageFileName); // On stocke le chemin relatif
                newBook.setFilePath(DB_PATH_FILE + bookFileName);   // On stocke le chemin relatif

                // 5. Sauvegarder en BDD
                bookDAO.createBook(newBook);

                // 6. Rediriger vers la liste des livres
                response.sendRedirect(request.getContextPath() + "/admin/books");

            } catch (SQLException e) {
                throw new ServletException("Erreur BDD lors de la création du livre", e);
            }
        }
    }

    /**
     * Helper pour sauvegarder un fichier uploadé sur le disque.
     * Renvoie le nom de fichier unique généré.
     */
    private String saveFile(Part part, String uploadDir) throws IOException {
        // Extrait le nom de fichier original (ex: "mon-livre.pdf")
        String originalFileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();

        // Sécurité : génère un nom unique pour éviter les conflits et les attaques (ex: 550e8400...-mon-livre.pdf)
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;

        // Chemin complet de destination
        String destination = uploadDir + uniqueFileName;

        // Écrit le fichier
        part.write(destination);

        return uniqueFileName;
    }
}