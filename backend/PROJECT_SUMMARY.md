# 🧼 WashApp - Système Intégré de Gestion de Lavage Automobile

**"Une solution ERP et Client complète pour transformer l'expérience du lavage automobile grâce au suivi en temps réel et à la gestion intelligente."**

---

## 🚀 Guide de Lancement Rapide

### 1. Backend (Spring Boot)
- **Prérequis** : Java 17+, Maven 3.9.6+
- **Configuration** : Actuellement configuré sur **H2 (base en mémoire)** pour une démonstration immédiate sans installation de base de données.
- **Commande** :
  ```bash
  cd backend
  mvn clean spring-boot:run
  ```
- **Console H2** : Accessible sur `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:washappdb`).

### 2. Frontend (Angular)
- **Prérequis** : Node.js 18+, Angular CLI 18
- **Installation** :
  ```bash
  cd frontend
  npm install --legacy-peer-deps
  ```
- **Lancement** :
  ```bash
  npm start
  ```
- **Accès** : `http://localhost:4200`

---

## 🛠️ Architecture Technique

### Backend : Spring Boot 3.2.4
- **Sécurité** : JWT (JSON Web Tokens) pour l'authentification et l'autorisation par rôles (Client, Admin).
- **Temps Réel** : WebSockets (STOMP/SockJS) pour envoyer les mises à jour de statut des véhicules.
- **Persistance** : Hibernate/JPA avec support PostgreSQL (Production) et H2 (Démonstration).
- **Migration** : Liquibase pour le versioning du schéma (désactivé temporairement pour H2).

### Frontend : Angular 18 + Tailwind CSS 3
- **Composants Standalone** : Architecture moderne et modulaire.
- **Cartographie** : Intégration avancée de `@angular/google-maps` (v17.2.1 pour compatibilité).
- **Gestion d'état** : Services réactifs avec RxJS.
- **Design Système** : Premium avec Tailwind CSS (Dark Mode pour Admin, Light/Modern pour Client).

---

## ✨ Fonctionnalités Clés

### 👤 Espace Client
1. **Carte Interactive** : Géolocalisation des stations et indicateurs d'occupation (Vert/Orange/Rouge).
2. **Réservation Multi-étapes** : Choix du type de lavage, créneau horaire et véhicule (BMW, etc.).
3. **Suivi en Direct** : Suivi visuel de l'avancement du lavage via WebSocket (Barre de progression).
4. **Boutique & Fidélité** : Achat de produits d'entretien et cumul de points/badges.

### 🛡️ Espace Admin (ERP)
1. **Dashboard Financier** : Visualisation du CA, des bénéfices et des dépenses avec graphiques via Chart.js.
2. **Gestion de la Queue (Kanban)** : Système de Drag-and-Drop pour changer l'état des véhicules (Attente -> En cours -> Séchage -> Prêt).
3. **Check-in Intelligent** : Validation des entrées par Scan QR Code ou saisie manuelle.
4. **Gestion des Stocks** : Alertes automatiques en cas de stock bas sur les produits.

---

## 📝 Credentials de Test (Mode Démo)
- **Login** : `admin_lavage`
- **Password** : `password`

---

*Développé avec passion pour une gestion moderne et efficace des stations de lavage.*
