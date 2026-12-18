# RéuniSport — réservation d'équipements sportifs (microservices Docker)

Application de la ligue RéuniSport : les clubs réservent des salles, des terrains, du matériel et du
transport ; l'administrateur gère le catalogue et voit toutes les réservations.

## 1. Installer et lancer le projet

**Il faut seulement :** [Docker Desktop](https://www.docker.com/products/docker-desktop/) ouvert et démarré, Git, et le
**port 80** libre. Pas besoin d'installer Java, PHP ou PostgreSQL : tout tourne dans Docker.

Ouvrir **PowerShell**, puis lancer ces commandes une par une.

**Étape 1 — Télécharger le projet**

```powershell
git clone -b demo https://github.com/BrightNight725/reservation-equipement.git
```

**Étape 2 — Entrer dans le dossier**

```powershell
cd reservation-equipement
```

**Étape 3 — Créer le fichier de configuration** (il est prêt à l'emploi, rien à modifier pour tester)

```powershell
Copy-Item .env.example .env
```

**Étape 4 — Lancer**

```powershell
docker compose up --build -d
```

La première fois, cela prend plusieurs minutes : Docker télécharge et construit tout.

**Étape 5 — Vérifier que les 8 conteneurs sont démarrés** (colonne `STATUS` : `Up`)

```powershell
docker compose ps
```

**Étape 6 — Ouvrir le site : http://localhost**

Si le catalogue affiche « Service indisponible », attendre 30 secondes et recharger : les services Java démarrent.

### Arrêter

| Commande | Effet |
|---|---|
| `docker compose down` | Arrête tout, **garde** les données |
| `docker compose down -v` | Arrête tout et **efface** les données |

### En cas de problème

| Ce qui s'affiche | Solution |
|---|---|
| `port is already allocated` ou erreur sur le port 80 | Un autre logiciel utilise le port 80 (WAMP, XAMPP, IIS…) : le fermer, puis refaire l'étape 4 |
| `The container name ... is already in use` | Une ancienne version du projet existe : faire `docker compose down` dans son dossier |
| `error during connect` | Docker Desktop n'est pas démarré |
| « Trop de tentatives de connexion » | Protection contre la force brute : attendre 1 minute |
| Mot de passe refusé après avoir modifié `.env` | Les comptes sont créés au premier démarrage : `docker compose down -v` (efface les données), puis étape 4 |

## 2. Comptes de test

Ils sont créés au premier démarrage. Les mots de passe sont dans le fichier `.env` (bloc `Compte admin`, à la fin).

| E-mail | Rôle | Mot de passe : la valeur de |
|---|---|---|
| `admin@exemple.fr` | Administrateur | `ADMIN_PASSWORD` |
| `club.basket@exemple.fr` | Club de basket | `SEED_CLUB_PASSWORD` |
| `club.tennis@exemple.fr` | Club de tennis | `SEED_CLUB_PASSWORD` |

5 équipements sont aussi créés : Salle Hoarau, Terrain de football de Champ Fleuri,
Kit d'entraînement basket, Salle multisports des Tamarins, Minibus de la ligue.

Pour un vrai site en ligne, il faut remplacer **toutes** les valeurs du `.env` : mots de passe d'au moins 12 caractères,
et `JWT_SECRET` par une clé aléatoire en Base64.

## 3. Démonstration en 5 minutes

1. Se connecter avec `club.basket@exemple.fr`, réserver la **Salle Hoarau** de **9 h à 12 h** → réservation enregistrée.
2. Se déconnecter, se connecter avec `club.tennis@exemple.fr`, demander la même salle le même jour de **11 h à 13 h**
   → refusé, « Créneau déjà réservé » (RG1). De **12 h à 14 h** → accepté.
3. Se connecter avec `admin@exemple.fr` → **Toutes les réservations** montre celles des deux clubs.
4. Toujours en admin, **Comptes clubs** : créer un compte (mot de passe de 12 caractères minimum), puis se connecter avec.
5. Arrêter un service, `docker compose stop equipement-service`, puis essayer de réserver → le site affiche un message
   d'erreur au lieu de planter (T6). Le relancer : `docker compose start equipement-service`.

## 4. Architecture (8 conteneurs)

```
Navigateur ──► gateway (Nginx, port 80 — le SEUL exposé)
                 ├── /                  ──► front
                 ├── /api/auth          ──► auth-service        (Java) ──► auth-db        (PostgreSQL)
                 ├── /api/equipements   ──► equipement-service  (Java) ──► equipement-db  (PostgreSQL)
                 └── /api/reservations  ──► reservation-service (Java) ──► reservation-db (PostgreSQL)
                                                   └── appelle http://equipement-service:8080
```

`equipement-service` correspond au `catalogue-service` du cahier des charges.

## 5. Choix techniques

| Choix | Pourquoi |
|---|---|
| **Java 21 + Spring Boot** pour les 3 services | Langage typé et robuste ; un seul langage côté serveur, donc chacun peut relire le code de l'autre |
| **Spring Data JPA** (ORM Hibernate) | Requêtes préparées automatiquement : pas d'injection SQL (S5) |
| **PostgreSQL 16**, une base par service | Chaque service est indépendant |
| **BCrypt** | Hachage lent et salé des mots de passe (S1) |
| **JWT** signé, valable 1 h | Chaque service vérifie lui-même la signature et le rôle (S4) |
| **Nginx** comme gateway | Un seul point d'entrée, en-têtes de sécurité, limite du nombre de connexions |
| **Bruno** pour tester l'API | Fichiers texte versionnés dans Git, avec vérifications automatiques |

## 6. API REST

🔒 = en-tête `Authorization: Bearer <token>` obligatoire. Exemples complets : [docs/api.md](docs/api.md).

| Méthode et route | Accès | Description | Codes |
|---|---|---|---|
| `POST /api/auth/login` | Public | Connexion `{email, password}` → `{token, tokenType, expiresIn, role}` | 200, 400, 401, 429 |
| `POST /api/auth/users` | 🔒 Admin | Crée un compte club `{email, password, clubName}` (F7) | 201, 400, 401, 403, 409 |
| `GET /api/auth/users` | 🔒 Admin | Liste des comptes clubs | 200, 401, 403 |
| `GET /api/equipements` | Public | Équipements actifs (`?type=SALLE` ; `?tous=true` pour l'admin) | 200, 401, 403 |
| `GET /api/equipements/{id}` | Public | Détail (404 si désactivé, sauf pour l'admin) | 200, 404 |
| `POST /api/equipements` | 🔒 Admin | Ajoute `{nom, type, lieu, capacite}` | 201, 400, 401, 403 |
| `PUT /api/equipements/{id}` | 🔒 Admin | Modifie ou désactive (`"actif": false`) | 200, 400, 401, 403, 404 |
| `POST /api/reservations` | 🔒 Club | Crée `{equipementId, date, heureDebut, heureFin}` | 201, 400, 401, 403, 404, 409, 503 |
| `GET /api/reservations/mes` | 🔒 Club | Réservations du club connecté | 200, 401, 403 |
| `GET /api/reservations?equipement=&date=` | 🔒 Admin | Toutes les réservations, filtrées | 200, 401, 403 |
| `DELETE /api/reservations/{id}` | 🔒 Club | Annule (RG4 : plus de 48 h avant ; RG6 : la sienne) | 204, 400, 401, 403, 404 |
| `GET /api/reservations/creneaux?equipement=&date=` | 🔒 Club, Admin | Créneaux libres et occupés (F8) | 200, 400, 401 |

## 7. Tests

**Tests unitaires (JUnit 5)** — lancés à la construction des images de `equipement-service` et
`reservation-service` (si un test échoue, l'image n'est pas construite). À la main, avec Docker uniquement :

```powershell
docker run --rm -v "${PWD}/reservation-service:/app" -w /app maven:3.9-eclipse-temurin-21 mvn test
```

| Service | Tests |
|---|---|
| reservation-service | 19 : règles RG1 à RG4, créneaux libres, lecture du jeton |
| equipement-service | 6 : accès 401 / 403, lecture du jeton |
| auth-service | 4 : création d'un compte club (hachage, 409, longueur du mot de passe). Non lancés à la construction : `mvn test -Dtest=UserServiceTest` |

**Tests de l'API (Bruno)** — dossier [docs/bruno](docs/bruno) :

1. Ouvrir ce dossier dans [Bruno](https://www.usebruno.com/) et choisir l'environnement `local`.
2. Remplir `adminPassword` et `clubPassword` avec les valeurs du `.env` (Bruno ne les écrit pas dans Git).
3. Vérifier que `dateResa` est entre 3 et 60 jours après aujourd'hui.
4. Lancer (*Run*) les dossiers `1-auth`, `2-catalogue` puis `3-reservations`, dans cet ordre.

Attendre **1 minute** avant de relancer `1-auth` : la gateway limite les connexions (réponse 429).
Le dossier `4-manuel` se lance à part : la requête 01 demande d'abord `docker compose stop equipement-service`.

## 8. Reste à faire

- Journal des connexions (S7)
- Registre RGPD (S8) et tableau des exigences de sécurité
- Healthchecks (T11) et HTTPS

Journal de bord du binôme : [docs/journal-de-bord.md](docs/journal-de-bord.md)
