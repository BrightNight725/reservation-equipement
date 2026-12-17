# RéuniSport — réservation d'équipements sportifs (microservices Docker)

Application de la ligue RéuniSport : les clubs réservent des salles, des terrains, du matériel et du
transport ; l'administrateur gère le catalogue et voit toutes les réservations.

## 1. Prérequis

- **Docker Desktop** (avec Docker Compose v2). Java et Maven tournent dans les conteneurs.
- Le **port 80** de la machine doit être libre.

## 2. Lancement

```powershell
git clone https://github.com/BrightNight725/reservation-equipement.git
cd reservation-equipement
Copy-Item .env.example .env
```

Ouvrir `.env` et choisir ses propres valeurs :

| Variable | Règle |
|---|---|
| `AUTH_DB_PASSWORD`, `EQUIP_DB_PASSWORD`, `RESA_DB_PASSWORD` | un mot de passe par base |
| `ADMIN_PASSWORD`, `SEED_CLUB_PASSWORD` | **12 caractères minimum**, sinon les comptes de test ne sont pas créés |
| `JWT_SECRET` | une clé aléatoire **en Base64** |

Pour fabriquer une clé `JWT_SECRET` :

```powershell
$octets = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($octets); [Convert]::ToBase64String($octets)
```

Puis lancer :

```powershell
docker compose up --build
```

| URL | Contenu |
|---|---|
| http://localhost | Site web |
| http://localhost/api/equipements | Exemple d'appel direct à l'API |

Arrêter : `docker compose down` (les données sont conservées dans les volumes).
Repartir de zéro (**efface les données**) : `docker compose down -v`.

## 3. Comptes de test (créés au premier démarrage)

| E-mail | Rôle | Club | Mot de passe |
|---|---|---|---|
| valeur de `ADMIN_EMAIL` (`admin@exemple.fr`) | ADMIN | — | valeur de `ADMIN_PASSWORD` dans `.env` |
| `club.basket@exemple.fr` | CLUB | Club de basket | valeur de `SEED_CLUB_PASSWORD` |
| `club.tennis@exemple.fr` | CLUB | Club de tennis | valeur de `SEED_CLUB_PASSWORD` |

5 équipements sont aussi créés : Salle Hoarau, Terrain de football de Champ Fleuri,
Kit d'entraînement basket, Salle multisports des Tamarins, Minibus de la ligue.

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
| **Java 21 + Spring Boot 3** pour les 3 services | Langage typé et robuste ; un seul langage côté serveur, donc chacun peut relire le code de l'autre |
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

**Tests de l'API (Bruno)** — dossier [docs/bruno](docs/bruno) :

1. Ouvrir ce dossier dans [Bruno](https://www.usebruno.com/) et choisir l'environnement `local`.
2. Remplir `adminPassword` et `clubPassword` avec les valeurs du `.env` (Bruno ne les écrit pas dans Git).
3. Vérifier que `dateResa` est entre 3 et 60 jours après aujourd'hui.
4. Lancer (*Run*) les dossiers `1-auth`, `2-catalogue` puis `3-reservations`, dans cet ordre.

Attendre **1 minute** avant de relancer `1-auth` : la gateway limite les connexions (réponse 429).
Le dossier `4-manuel` se lance à part : la requête 01 demande d'abord `docker compose stop equipement-service`.

## 8. Reste à faire

- Site web : connexion, catalogue, réservation, vue admin (la page actuelle est une page de test)
- Création d'un compte club par l'admin (F7), journal des connexions (S7)
- Registre RGPD (S8), tableau des exigences de sécurité, healthchecks (T11)

Journal de bord du binôme : [docs/journal-de-bord.md](docs/journal-de-bord.md)
