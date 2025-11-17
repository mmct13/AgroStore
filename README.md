# 🛒 AgroStore - Plateforme E-Commerce Hybride (Jakarta EE)

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-000000?style=for-the-badge&logo=jakartaee&logoColor=white)
![WildFly](https://img.shields.io/badge/WildFly-13284C?style=for-the-badge&logo=wildfly&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-005C84?style=for-the-badge&logo=mysql&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-563D7C?style=for-the-badge&logo=bootstrap&logoColor=white)

**AgroStore** est une application web e-commerce complète développée en **Java (Jakarta EE)**. Elle propose une approche hybride innovante permettant la vente simultanée de **produits numériques** (E-Books avec téléchargement sécurisé) et de **produits physiques** (Supermarché avec gestion de stock et expédition).

## 🚀 Fonctionnalités Clés

### 👤 Front-Office (Client)
* **Catalogue Hybride :** Navigation distincte entre la Librairie (Numérique) et le Supermarché (Physique).
* **Recherche Avancée :** Moteur de recherche filtrant par titre, description ou auteur.
* **Panier Intelligent :** Gestion mixte (Livres + Produits physiques) au sein de la même session.
* **Compte Client :** Inscription, Connexion et fonctionnalité "Se souvenir de moi".
* **Bibliothèque "Mes Livres" :** Espace personnel pour télécharger les E-Books achetés (liens sécurisés et uniques).
* **Paiement & Checkout :** Validation de commande avec gestion des stocks en temps réel.

### 🛡️ Back-Office (Administrateur)
* **Tableau de Bord :** Vue d'ensemble des activités.
* **Gestion des Livres (CRUD) :** Ajout/Modif/Suppr avec upload de fichiers (PDF/ePub) et couvertures.
* **Gestion du Supermarché (CRUD) :** Gestion des produits, prix, images et **suivi du stock**.
* **Suivi des Commandes :** Gestion du statut des livraisons physiques (En attente -> Expédié -> Livré).
* **Rapports Financiers :** Historique complet et unifié des ventes (numériques et physiques).
* **Gestion Utilisateurs :** Vue d'ensemble des clients inscrits.

### 🔐 Sécurité & Architecture
* **Architecture MVC :** Séparation claire (Servlets, JSP, DAO/Models).
* **Authentification Robuste :** Hachage des mots de passe avec **BCrypt**.
* **Contrôle d'Accès :** Filtres de sécurité (Servlets Filters) pour protéger les routes `/admin/*`.
* **Téléchargement Sécurisé :** Vérification des droits d'achat avant de servir les fichiers (streaming).
* **Sécurité des Données :** Prévention des injections SQL (PreparedStatements) et XSS (JSTL).
* **Uploads Sécurisés :** Renommage automatique des fichiers (UUID) pour éviter les conflits et failles.

---

## 🛠️ Stack Technique

* **Langage :** Java 17+ (Jakarta EE 10)
* **Serveur d'Application :** WildFly 27+ (ou supérieur)
* **Base de Données :** MySQL 8.0
* **Frontend :** JSP, JSTL, Bootstrap 5 (Responsive & Mobile-first)
* **Build Tool :** Maven
* **IDE Recommandé :** IntelliJ IDEA Ultimate

---

## ⚙️ Guide d'Installation

### 1. Base de Données
1.  Créez une base de données MySQL nommée `ebook_store_db`.
2.  Importez le script SQL fourni (`database_backup.sql`) situé à la racine du projet.

### 2. Système de Fichiers (Stockage Externe)
L'application stocke les fichiers (images et ebooks) en dehors du WAR pour garantir la persistance des données.
Créez l'arborescence suivante sur votre disque **C:** (Windows) :
```text
C:/
└── agrobooks_uploads/
    ├── files/  (pour les fichiers PDF/ePubs)
    └── imgs/   (pour les images de couverture)
