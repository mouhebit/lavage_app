# Documentation du Projet WashApp — État Actuel

> **Dernière mise à jour :** Avril 2026

---

## 📌 Présentation

Application SaaS de gestion de stations de lavage auto (Tunisie). Trois profils :
1. **Client (`ROLE_USER`)** : Boutique, réservations, fidélité, historique.
2. **Admin Lavage (`ROLE_ADMIN_LAVAGE`)** : Gestion de SA station (sessions, stocks, finances, shifts).
3. **Super Admin (`ROLE_SUPER_ADMIN`)** : Gestion globale de la plateforme.

---

## 🛠️ Architecture

| Couche | Technologie |
|---|---|
| Backend | Spring Boot 3.x · Java 17 · Spring Security JWT · Hibernate/JPA · PostgreSQL |
| Frontend | Angular 17+ · Tailwind CSS · Standalone Components |
| Emails | JavaMail · SMTP Gmail (HTML emails) |
| Auth | JWT stateless · `@PreAuthorize` sur chaque endpoint |

**Ports :** Backend `8080` | Frontend `4201`

---

## ✅ Fonctionnalités implémentées

### 🔐 Authentification
- Login par **username OU email** + mot de passe
- Inscription client avec validation
- **Forgot Password / Reset Password** par email HTML cliquable
- Déconnexion côté interface (User & Admin)
- Blocage de compte → `User.enabled = false` → rejeté à l'auth Spring Security

### 👤 Rôles & Sécurité
- Rôles officiels : `ROLE_USER`, `ROLE_ADMIN_LAVAGE`, `ROLE_SUPER_ADMIN`
- `@PreAuthorize` class-level sur `SuperAdminController` (tous les endpoints = SUPER_ADMIN)
- Isolation des données Dashboard : un Admin ne voit que SA station (vérification propriétaire)
- `CarWashController` : création/modif/suppression réservée au SUPER_ADMIN

### 🏠 Espace Client (ROLE_USER)
- Boutique produits + panier + checkout + historique commandes
- Programme de fidélité (points, badges, parrainage)
- Réservation en ligne (carte + formulaire)
- Profil & véhicules
- Tracking en temps réel (WebSocket)

### 🔧 Espace Admin Lavage (ROLE_ADMIN_LAVAGE)
- Dashboard KPIs (CA du jour, véhicules traités, taux d'occupation, heures de pointe)
- Gestion de la file d'attente (sessions live)
- Gestion des types de lavage (prix, durée)
- Planning des shifts (horaires, capacité)
- Inventaire produits
- Finance (revenus journaliers/mensuels, dépenses)

### 🌐 Espace Super Admin (ROLE_SUPER_ADMIN) — **NOUVEAU**
Accessible via `/superadmin` (redirection automatique à la connexion).

**Interface 5 onglets :**

| Onglet | Fonctionnalités |
|---|---|
| **Vue d'ensemble** | KPIs globaux (nb stations, abonnements actifs/suspendus/expirant bientôt, nb utilisateurs, CA plateforme du jour) + tableau performance par station |
| **Stations** | Liste complète avec statut abonnement, boutons : Modifier ✏️ · Gérer Abo 💳 · Suspendre/Activer ⏸️▶️ · Supprimer 🗑️ |
| **+ Nouvelle Station** | Formulaire en une étape : infos station + compte gérant (username, email, mdp) + plan d'abonnement → création atomique + **email de bienvenue automatique** |
| **Utilisateurs** | Liste filtrée (Tous / Admins / Clients) avec blocage/activation de compte |
| **Journal** | 50 dernières actions avec icônes, auteur, horodatage |

**Sécurité :**
- Tous les endpoints `/api/superadmin/**` protégés par `@PreAuthorize("hasRole('SUPER_ADMIN')")` au niveau classe
- Chaque action est enregistrée dans `SuperAdminActivityLog` (audit trail complet)
- Suspension d'une station → abonnement `SUSPENDED` + compte admin `enabled=false`

---

## 🗄️ Modèles de données notables

| Entité | Rôle |
|---|---|
| `User` | Champ `enabled` pour blocage de compte |
| `CarWash` | Lié à un `User` admin |
| `Subscription` | `ACTIVE / SUSPENDED / EXPIRED / PENDING` par station |
| `SuperAdminActivityLog` | Audit trail de toutes les actions superadmin |

---

## ⚙️ Configuration

```yaml
# Backend — application.yml
server.port: 8080
spring.datasource: PostgreSQL (lavagedb)
spring.mail: Gmail SMTP (TLS 587)
app.jwtExpirationMs: 86400000  # 24h
```

---

## 🚀 Démarrage

```bash
# Backend
cd backend && mvn spring-boot:run

# Frontend
cd frontend && npx ng serve --port 4201
```

---

## 📋 Prochaines étapes suggérées

- [ ] Export CSV/PDF des stations et abonnements
- [ ] Tableau comparatif des performances entre stations (graphiques)
- [ ] Notifications push (abonnements expirant < 7 jours)
- [ ] Passerelle de paiement pour renouvellement automatique
- [ ] Réinitialisation du mot de passe admin directement depuis la console SuperAdmin
