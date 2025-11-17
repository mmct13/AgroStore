package com.agrobooks.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // 1. On met les infos de connexion EN CLAIR (la mauvaise pratique)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/agrobooks_db?serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; // Met ton mot de passe Laragon/MySQL ici

    // 2. On doit charger le driver manuellement
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Cette erreur signifie que le pom.xml est incorrect
            throw new RuntimeException("Driver MySQL introuvable! Vérifie ton pom.xml", e);
        }
    }

    /**
     * Méthode publique pour obtenir une connexion.
     * ATTENTION : Crée une NOUVELLE connexion à chaque appel (inefficace !)
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}