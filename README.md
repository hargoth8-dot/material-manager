# 🧰 Material Manager — Gestionnaire de matériel Warhammer Clubs

**Material Manager** est une application web complète permettant la **gestion du matériel de clubs de jeux de figurines (Warhammer, etc.)**, développée avec **Java Spring Boot**, **React**, et **Docker**.  
Le projet repose sur une architecture **multi-modules** (API Catalog + API Messaging) et une interface web moderne pour gérer, trier et partager le matériel disponible entre membres d’un club.

---

## 🚀 Fonctionnalités principales

### 🎯 Backend (Spring Boot 3.3.2 / Java 21)
- **Deux services indépendants** :
  - `api-catalog` : gestion des utilisateurs, matériels, types, images et profils
  - `api-messaging` : messagerie interne entre utilisateurs
- **Authentification JWT** (login, register, refresh token)
- **Rôles utilisateur** : `USER` et `ADMIN`
- **CRUD complet** :
  - Types de matériel (tables, décors, armées, etc.)
  - Matériels (image, propriétaire, description, disponibilité)
- **Profil utilisateur** : affiche les 5 derniers matériels ajoutés
- **Sécurité** : bcrypt, CORS configuré, filtre JWT, validation token
- **Base de données** : MySQL 8 (via Docker)
- **Migration de schéma** : Flyway
- **Tests unitaires JUnit** (ex. `UserServiceTest`)
- **Encodage UTF-8** configuré

### 🖥️ Frontend (React + Vite)
- Authentification JWT (login / register)
- Context global `AuthProvider` pour la session utilisateur
- Routes protégées selon les rôles (`ProtectedRoute`)
- Pages :
  - Accueil
  - Login / Register
  - Matériels (CRUD, tri, filtre, pagination)
  - Profil utilisateur
  - Messagerie interne (prévue)
- Interface **responsive**, **claire** et **fluide**
- Axios + Interceptor (injection automatique du token)
- SweetAlert2 pour les alertes

### 🧱 Infrastructure (Docker)
- Docker multi-conteneurs via `docker-compose.yml`
- Services :
  - `api-catalog` (port 8090 → 8080)
  - `api-messaging` (port 8091 → 8080)
  - `mysql` (port 3307 → 3306)
  - `adminer` (port 8085)
  - `frontend` (port 5173 ou 80 en prod)
- Volumes persistants (`db_data`, `uploads`)
- Configuration prête pour déploiement sur NAS Synology ou VPS

---

## ⚙️ Installation locale

### 🧩 Prérequis
- **Docker Desktop** installé
- **Java 21** et **Maven 3.9+**
- **Node.js 20+** (pour le frontend)
- Ports libres : `8090`, `8091`, `3307`, `8085`, `5173`

### 🐳 Démarrage avec Docker

```bash
cd infra
docker compose up -d --build
