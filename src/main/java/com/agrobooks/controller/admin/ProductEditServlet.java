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

@WebServlet(urlPatterns = {"/admin/products/edit", "/admin/products/update"})
@MultipartConfig
public class ProductEditServlet extends HttpServlet {

    private static final String UPLOAD_DIR_IMG = "C:/agrobooks_uploads/imgs/";
    private static final String DB_PATH_IMG = "/uploads/imgs/";

    private ProductDAO productDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
    }

    // 1. Afficher le formulaire pré-rempli
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Product product = productDAO.findById(id);

            if (product != null) {
                request.setAttribute("product", product);
                request.getRequestDispatcher("/WEB-INF/views/admin/edit-product.jsp")
                        .forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/products");
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Erreur chargement produit", e);
        }
    }

    // 2. Traiter la mise à jour
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Récupération des champs
            int id = Integer.parseInt(request.getParameter("id"));
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            BigDecimal price = new BigDecimal(request.getParameter("price"));
            int stock = Integer.parseInt(request.getParameter("stock"));
            String currentImagePath = request.getParameter("currentImagePath");

            // Gestion Image
            Part imagePart = request.getPart("imageFile");
            String imagePathToSave = currentImagePath; // Par défaut, on garde l'ancienne

            if (imagePart != null && imagePart.getSize() > 0) {
                // Une nouvelle image a été envoyée
                String newFileName = saveFile(imagePart, UPLOAD_DIR_IMG);
                imagePathToSave = DB_PATH_IMG + newFileName;
            }

            // Création objet
            Product p = new Product();
            p.setId(id);
            p.setName(name);
            p.setDescription(description);
            p.setPrice(price);
            p.setStock(stock);
            p.setImagePath(imagePathToSave);

            // Update BDD
            productDAO.updateProduct(p);

            response.sendRedirect(request.getContextPath() + "/admin/products");

        } catch (SQLException e) {
            throw new ServletException("Erreur mise à jour produit", e);
        }
    }

    private String saveFile(Part part, String uploadDir) throws IOException {
        String originalFileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;
        part.write(uploadDir + uniqueFileName);
        return uniqueFileName;
    }
}