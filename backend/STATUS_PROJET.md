# Documentation de Reprise du Projet : Application de Gestion de Lavage Auto

Ce document résume l'état actuel du projet et définit la feuille de route pour permettre à une autre IA de reprendre le travail sans erreurs.

## 📌 Présentation du Projet
L'objectif est de créer une application web complète (SaaS) pour la gestion des stations de lavage auto en Tunisie, avec trois profils d'utilisateurs :
1. **Client (ROLE_USER)** : Réserve des créneaux, suit ses réservations.
2. **Admin Station (ROLE_WASH_ADMIN)** : Gère sa station (types de lavage, horaires/shifts, réservations).
3. **Super Admin (ROLE_SUPER_ADMIN)** : Gère les stations et les administrateurs.

---

## 🛠️ Architecture Technique
- **Backend** : Spring Boot 3.x, Java 17, Spring Security (JWT), Hibernate/JPA, H2 Database (pour le développement).
- **Frontend** : Angular 17+, Bootstrap/Vanilla CSS (en cours d'intégration).

---

## ✅ Ce qui a été réalisé

### 1. Backend (Spring Boot)
- **Sécurité et Auth** : Système complet JWT implémenté (`security` package, `AuthController`, `JwtUtils`).
- **Modèles de Données (Entities)** :
    - `User` & `Role` : Gestion des utilisateurs et des rôles.
    - `CarWash` : Station de lavage liée à un administrateur.
    - `WashType` : Types de lavage avec prix et durée estimée.
    - `Shift` : Planning de présence (ex: Equipe A de 08h à 14h avec une certaine capacité).
    - `Booking` : Réservations avec statut (`PENDING`, `CONFIRMED`, `CANCELLED`).
- **Repositories** : Tous les repositories JPA de base sont créés.
- **Services Clés** :
    - `AvailabilityService` : **Cœur de l'application**. Algorithme qui calcule les créneaux libres en fonction des shifts, de la durée du lavage choisi et des réservations existantes pour éviter le surbooking.
    - `CarWashService` : Logique CRUD pour les stations.
- **Controllers** :
    - `AuthController` : Inscription et Connexion.
    - `CarWashController` : Gestion des stations de lavage (CRUD).

### 2. Frontend (Angular)
- **Infrastructure** : Configuration de base Angular.
- **Authentification** : 
    - `LoginComponent` : Formulaire de connexion opérationnel.
    - `AuthService` : Gestion des appels API login/signup.
    - `TokenStorageService` : Gestion du JWT dans `sessionStorage`.
    - `AuthInterceptor` : Ajoute automatiquement le token JWT dans les headers des requêtes sortantes.
    - `AuthGuard` : Protection des routes.

---

## 📅 État Actuel (Où en sommes-nous ?)
Nous avons posé toutes les fondations (Base de données, Sécurité, Auth). Le système est prêt à recevoir la logique métier spécifique au client et à l'admin.

---

## 🚀 Prochaines Étapes (Feuille de Route)

### 1. Backend (Priorités)
1. **Contrôleur WashType & Shift** : Permettre à un `WASH_ADMIN` d'ajouter ses types de lavage et ses horaires de travail pour sa station.
2. **Contrôleur Booking** :
    - Endpoint client pour lister les créneaux disponibles (appel à `AvailabilityService`).
    - Endpoint client pour créer une réservation.
    - Endpoint admin pour changer le statut d'une réservation (`CONFIRMED`, `COMPLETED`, etc.).

### 2. Frontend (Priorités)
1. **Dashboard Admin Station** : 
    - Vue pour gérer sa station.
    - Calendrier/Liste des réservations du jour.
2. **Interface Client** :
    - Liste des stations disponibles.
    - Formulaire de réservation (Sélecteur de date -> Appel API disponibilité -> Choix du créneau).
3. **Dashboard Super Admin** : Liste et création de stations.

---

## 💡 Instructions Cruciales pour l'IA suivante
- **Logique de Réservation** : Ne jamais créer une réservation directement sans vérifier la disponibilité via `AvailabilityService`.
- **Relations JPA** : Toute station (`CarWash`) doit être rattachée à un utilisateur possédant le rôle `ROLE_WASH_ADMIN`.
- **Validation** : Les DTO (dans `payload.request`) utilisent `jakarta.validation`. Toujours maintenir cette cohérence.
- **Frontend** : Utiliser l'intercepteur configuré pour tous les nouveaux services. Les routes doivent être protégées via `AuthGuard`.
- **Base de données** : Le fichier `application.yml` utilise une base H2 en mémoire. Pour la production, il faudra passer à MySQL/PostgreSQL.

---

*Fait le 27 Mars 2026*
