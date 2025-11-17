package com.agrobooks.controller.admin;

import com.agrobooks.dao.ProductDAO;
import com.agrobooks.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet(urlPatterns = {"/admin/products/new", "/admin/products/create"})
@MultipartConfig // Indispensable pour l'upload
public class ProductFormServlet extends HttpServlet {

    // On réutilise les mêmes dossiers que pour les livres pour simplifier
    private static final String UPLOAD_DIR_IMG = "C:/agrobooks_uploads/imgs/";
    private static final String DB_PATH_IMG = "/uploads/imgs/";

    private ProductDAO productDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
    }

    // Affiche le formulaire
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getServletPath().equals("/admin/products/new")) {
            request.getRequestDispatcher("/WEB-INF/views/admin/add-product.jsp")
                    .forward(request, response);
        }
    }

    // Traite l'envoi du formulaire
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getServletPath().equals("/admin/products/create")) {
            try {
                // 1. Récupérer les champs
                String name = request.getParameter("name");
                String description = request.getParameter("description");
                BigDecimal price = new BigDecimal(request.getParameter("price"));
                int stock = Integer.parseInt(request.getParameter("stock")); // <-- Le stock

                // 2. Gérer l'image
                Part imagePart = request.getPart("imageFile");
                String imageFileName = saveFile(imagePart, UPLOAD_DIR_IMG);

                // 3. Créer l'objet
                Product newProduct = new Product();
                newProduct.setName(name);
                newProduct.setDescription(description);
                newProduct.setPrice(price);
                newProduct.setStock(stock);
                newProduct.setImagePath(DB_PATH_IMG + imageFileName);

                // 4. Sauvegarder
                productDAO.createProduct(newProduct);

                // 5. Redirection
                response.sendRedirect(request.getContextPath() + "/admin/products");

            } catch (SQLException e) {
                throw new ServletException("Erreur lors de la création du produit", e);
            }
        }
    }

    /**
     * Helper pour sauvegarder le fichier.
     * NETTOIE LE NOM pour éviter les problèmes d'accents et d'espaces.
     */
    private String saveFile(Part part, String uploadDir) throws IOException {
        // 1. Récupérer le nom brut pour extraire l'extension
        String submittedFileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();

        // 2. Récupérer l'extension (ex: .jpg, .png, .pdf)
        String extension = "";
        int i = submittedFileName.lastIndexOf('.');
        if (i > 0) {
            extension = submittedFileName.substring(i);
        }

        // 3. Générer un nom 100% sûr (UUID + Extension)
        // On jette le nom d'origine "Capture d'écran..." à la poubelle
        String uniqueFileName = UUID.randomUUID().toString() + extension;

        // 4. Écrire le fichier
        part.write(uploadDir + uniqueFileName);

        return uniqueFileName;
    }
}