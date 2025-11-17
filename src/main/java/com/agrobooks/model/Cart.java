package com.agrobooks.model;
import com.agrobooks.model.Product;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

// L'objet Panier qu'on stockera en session
public class Cart {

    // On utilise une Map pour un accès rapide par ID de livre
    private Map<Integer, CartItem> items = new HashMap<>();
    // Pour les produits physiques, on gère la quantité !
    private Map<Integer, Integer> productQuantities = new HashMap<>();
    private Map<Integer, Product> productDetails = new HashMap<>();

    public void addItem(Book book) {
        // Pour des E-books, on n'ajoute qu'une fois.
        if (!items.containsKey(book.getId())) {
            items.put(book.getId(), new CartItem(book));
        }
    }

    public void addProduct(Product product, int quantity) {
        int currentQty = productQuantities.getOrDefault(product.getId(), 0);
        productQuantities.put(product.getId(), currentQty + quantity);
        productDetails.put(product.getId(), product);
    }

    public void removeProduct(int productId) {
        productQuantities.remove(productId);
        productDetails.remove(productId);
    }

    public void removeItem(int bookId) {
        items.remove(bookId);
    }

    public Map<Integer, CartItem> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;

        // Total Livres
        for (CartItem item : items.values()) {
            total = total.add(item.getBook().getPrice());
        }

        // Total Produits (Prix * Quantité)
        for (Integer pid : productQuantities.keySet()) {
            Product p = productDetails.get(pid);
            int qty = productQuantities.get(pid);
            BigDecimal lineTotal = p.getPrice().multiply(new BigDecimal(qty));
            total = total.add(lineTotal);
        }

        return total;
    }
    public Map<Integer, Integer> getProductQuantities() { return productQuantities; }
    public Map<Integer, Product> getProductDetails() { return productDetails; }

    public boolean isEmpty() {
        return items.isEmpty() && productQuantities.isEmpty();
    }

    public void clear() {
        items.clear();
        productQuantities.clear();
        productDetails.clear();
    }
}