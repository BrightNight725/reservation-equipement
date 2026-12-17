# Documentation de l'API — exemples de requêtes et réponses

Base : `http://localhost` (tout passe par la gateway). Format : JSON.
Erreurs : `{"erreur": "message"}` pour les équipements et les réservations, `{"error": "message"}` pour la connexion.

🔒 = il faut l'en-tête `Authorization: Bearer <token>`. Sans lui : `401 {"erreur":"Authentification requise"}`.
Jeton faux ou expiré : `401 {"erreur":"Jeton invalide ou expiré"}`.

## Authentification

### POST /api/auth/login — public
```http
POST /api/auth/login
Content-Type: application/json

{"email": "club.basket@exemple.fr", "password": "••••••••"}
```
```json
200 OK
{"token": "eyJhbGciOi...", "tokenType": "Bearer", "expiresIn": 3600, "role": "CLUB"}
```
Erreurs : `400 {"error":"Donnees invalides"}` · `401 {"error":"Identifiants invalides"}` ·
`429` trop de tentatives (la gateway limite à 5 par minute et par adresse IP).

Contenu du jeton (partie centrale décodée) :
```json
{"sub": "2", "email": "club.basket@exemple.fr", "role": "CLUB", "iat": 1797500000, "exp": 1797503600}
```

### POST /api/auth/users — 🔒 admin (F7)
```json
{ "email": "club.volley@exemple.fr", "password": "<12 caractères minimum>", "clubName": "Club de volley" }
```
Réponse **201** (le mot de passe n'est jamais renvoyé) :
```json
{ "id": 4, "email": "club.volley@exemple.fr", "clubName": "Club de volley" }
```
Erreurs : **400** champ mal rempli ou mot de passe trop court, **401** sans jeton, **403** si ce n'est pas l'admin,
**409** si l'e-mail est déjà utilisé.

### GET /api/auth/users — 🔒 admin (F7)
Liste des comptes clubs, au même format.

## Catalogue

### GET /api/equipements — public
```json
200 OK
[
  {"id": 1, "nom": "Salle Hoarau", "type": "SALLE", "lieu": "Saint-Pierre", "capacite": 150, "actif": true},
  {"id": 5, "nom": "Minibus de la ligue", "type": "TRANSPORT", "lieu": "Saint-Denis", "capacite": 9, "actif": true}
]
```
Paramètres : `?type=SALLE|TERRAIN|MATERIEL|TRANSPORT` · `?tous=true` (admin : inclut les désactivés).

### GET /api/equipements/{id} — public
`200` l'équipement · `404 {"erreur":"Équipement introuvable"}` s'il n'existe pas **ou est désactivé** (RG5).

### POST /api/equipements — 🔒 admin
```json
{"nom": "Sonorisation portable", "type": "MATERIEL", "lieu": "Saint-Denis", "capacite": 2}
```
`201` l'équipement créé (`actif: true`) · `400 {"erreur":"type : doit être SALLE, TERRAIN, MATERIEL ou TRANSPORT"}`.

### PUT /api/equipements/{id} — 🔒 admin
Même corps que POST, plus `"actif": false` pour **désactiver** (ou `true` pour réactiver). `200` l'équipement modifié.

## Réservations

### POST /api/reservations — 🔒 club
```json
{"equipementId": 1, "date": "2027-01-20", "heureDebut": "09:00", "heureFin": "12:00"}
```
```json
201 Created
{"id": 1, "equipementId": 1, "equipementNom": "Salle Hoarau", "clubId": 2,
 "clubNom": "Club de basket", "date": "2027-01-20",
 "heureDebut": "09:00:00", "heureFin": "12:00:00", "creeLe": "2026-12-17T09:36:40"}
```
`clubNom` vaut `null` tant que auth-service ne met pas le nom du club dans le jeton.

| Cas | Réponse |
|---|---|
| Créneau qui chevauche une réservation (RG1) | `409 {"erreur":"Créneau déjà réservé"}` |
| Moins d'1 h / plus de 8 h / hors 7 h–22 h (RG2) | `400` message précis |
| Dans le passé / plus de 60 jours (RG3) | `400` message précis |
| Équipement inexistant ou désactivé (RG5) | `404 {"erreur":"Équipement introuvable ou désactivé"}` |
| equipement-service arrêté (T6) | `503 {"erreur":"Le service Équipements est momentanément indisponible. Réessayez dans quelques instants."}` |
| Compte admin | `403` (seuls les clubs réservent) |

### GET /api/reservations/mes — 🔒 club
`200` tableau des réservations du club connecté uniquement (RG6).

### GET /api/reservations?equipement=1&date=2027-01-20 — 🔒 admin
`200` tableau ; les deux filtres sont facultatifs.

### DELETE /api/reservations/{id} — 🔒 club
`204` (pas de contenu) · `403 {"erreur":"Cette réservation ne vous appartient pas"}` (RG6) ·
`400 {"erreur":"Annulation impossible : la réservation commence dans moins de 48 heures"}` (RG4) · `404`.

### GET /api/reservations/creneaux?equipement=1&date=2027-01-20 — 🔒 club, admin (F8)
```json
200 OK
{"equipement": 1, "date": "2027-01-20",
 "occupes": [{"debut": "09:00:00", "fin": "12:00:00"}],
 "libres":  [{"debut": "07:00:00", "fin": "09:00:00"}, {"debut": "12:00:00", "fin": "22:00:00"}]}
```
