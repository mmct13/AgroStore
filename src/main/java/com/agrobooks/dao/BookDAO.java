package com.agrobooks.dao;

import com.agrobooks.db.DatabaseConnection;
import com.agrobooks.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    /**
     * Récupère TOUS les livres pour la page catalogue.
     */
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author")); // <-- AJOUTE CETTE LIGNE
                book.setDescription(rs.getString("description"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setImagePath(rs.getString("imagePath"));
                book.setFilePath(rs.getString("filePath"));
                books.add(book);
            }
        }
        return books;
    }

    /**
     * Crée un nouveau livre dans la base de données.
     * C'est pour ton BACK-OFFICE (Upload).
     */
    public void createBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, description, price, imagePath, filePath) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor()); // <-- AJOUT
            stmt.setString(3, book.getDescription()); // (était 2)
            stmt.setBigDecimal(4, book.getPrice()); // (était 3)
            stmt.setString(5, book.getImagePath()); // (était 4)
            stmt.setString(6, book.getFilePath()); // (était 5)

            stmt.executeUpdate();
        }
    }

    /**
     * Trouve un livre spécifique par son ID.
     */
    public Book findBookById(int bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE id = ?";
        Book book = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    book = new Book();
                    book.setId(rs.getInt("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author")); // <-- AJOUTE CETTE LIGNE
                    book.setDescription(rs.getString("description"));
                    book.setPrice(rs.getBigDecimal("price"));
                    book.setImagePath(rs.getString("imagePath"));
                    book.setFilePath(rs.getString("filePath"));
                }
            }
        }
        return book; // Retourne le livre trouvé (ou null)
    }

    /**
     * Supprime un livre de la base de données par son ID.
     */
    public void deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            stmt.executeUpdate();
        }
    }

    /**
     * Met à jour un livre existant dans la base de données.
     */
    public void updateBook(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, description = ?, price = ?, " +
                "imagePath = ?, filePath = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor()); // <-- AJOUT
            stmt.setString(3, book.getDescription()); // (était 2)
            stmt.setBigDecimal(4, book.getPrice()); // (était 3)
            stmt.setString(5, book.getImagePath()); // (était 4)
            stmt.setString(6, book.getFilePath()); // (était 5)
            stmt.setInt(7, book.getId()); // (était 6)

            stmt.executeUpdate();
        }
    }

    /**
     * Recherche des livres dont le titre OU la description
     * contient le terme de recherche.
     */
    public List<Book> searchBooks(String query) throws SQLException {
        List<Book> books = new ArrayList<>();

        // On cherche dans le titre OU la description
        String sql = "SELECT * FROM books WHERE title LIKE ? OR description LIKE ? OR author LIKE ?";

        // Le terme de recherche doit être entouré de '%'
        String searchQuery = "%" + query + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, searchQuery);
            stmt.setString(2, searchQuery);
            stmt.setString(3, searchQuery);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Book book = new Book();
                    book.setId(rs.getInt("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author")); // <-- AJOUTE CETTE LIGNE
                    book.setDescription(rs.getString("description"));
                    book.setPrice(rs.getBigDecimal("price"));
                    book.setImagePath(rs.getString("imagePath"));
                    book.setFilePath(rs.getString("filePath"));
                    books.add(book);
                }
            }
        }
        return books;
    }
}