package com.agrobooks.model;

// Cette classe simple représente un livre DANS le panier
// On pourrait y ajouter une "quantité" si on vendait des livres physiques
public class CartItem {

    private Book book;

    public CartItem(Book book) {
        this.book = book;
    }

    public Book getBook() {
        return book;
    }

    // On pourrait ajouter des méthodes comme getTotalPrice() si on avait une quantité
}