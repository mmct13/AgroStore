package com.agrobooks.utils;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    /**
     * Hashe un mot de passe en clair.
     * @param plainPassword Le mot de passe de l'utilisateur.
     * @return Un hash BCrypt.
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    /**
     * Vérifie si un mot de passe en clair correspond à un hash.
     * @param plainPassword Le mot de passe entré par l'utilisateur.
     * @param hashedPassword Le hash stocké en BDD.
     * @return true si ça correspond, false sinon.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }


    // --- UTILITAIRE POUR METTRE À JOUR TON ADMIN ---
    public static void main(String[] args) {
        // Change "tonMotDePasseAdmin" par ce que tu veux
        String adminPassword = "mmct123C";

        String hash = hashPassword(adminPassword);

        System.out.println("--- HASH POUR TON ADMIN ---");
        System.out.println("Copie-colle ce hash dans ta BDD pour 'admin@tonsite.com':");
        System.out.println(hash);
        // Le hash ressemblera à : $2a$10$r... (très long)
    }
}