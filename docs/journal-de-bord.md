# Journal de bord

Une ligne par séance **et par membre** : ce qui a été fait, difficultés, solutions.
À remplir à la fin de chaque séance (le prof le vérifie).

| Séance | Date | Membre | Ce que j'ai fait | Difficultés | Solutions |
|---|---|---|---|---|---|
| 1 | 10/12 | A (BrightNight725) | Création du dépôt GitHub et des branches `main` / `develop` ; structure du projet, `.gitignore`, `.env.example` (PR #1, #2) ; `docker-compose.yml` avec les 8 conteneurs, volumes nommés et réseau interne (PR #3) ; gateway Nginx : routes `/api/...`, en-têtes de sécurité, limite sur `/api/auth/login` (PR #4) ; relecture et fusion de la PR #5 de B ; début d'auth-service : projet Spring Boot, Dockerfile, entité `User` et repository, puis BCrypt, jeton JWT 1 h et route `POST /api/auth/login` (branche `feature/auth-service`, pas encore fusionnée) | `docker compose up --build` échouait : « pas de Dockerfile dans reservation-service » | Le Dockerfile était dans la PR de B pas encore fusionnée ; après la fusion de la PR #6 dans `develop`, le dossier est complet. *(À compléter par A)* |
| 1 | 10/12 | B (Kilyan Hoarau) | Répartition des tâches ; avec l'aide d'un assistant IA (Claude), écriture d'equipement-service (catalogue, ajout/modification, désactivation RG5, 3 tests JUnit) et de reservation-service (RG1 à RG6, créneaux libres, appel HTTP au service équipements avec 503, 16 tests JUnit) ; étude du code : fiche `Equipement`, controller GET/POST/PUT, codes 200/201/401/403/404, décodage d'un jeton JWT ; envoi sur GitHub en 2 branches et 2 PR (#5 fusionnée par A, #6) ; renommage catalogue-service → equipement-service pour suivre la compose de A | 1) Premier commit signé « Ton Prénom Nom » (commande copiée sans remplacer le nom). 2) Un ancien fichier Python `requirements.txt` allait partir avec le service Java. 3) Confusion entre 401 et 403. 4) Nouveau mot de passe du `.env` non pris en compte | 1) `git config user.name/email`, `git commit --amend --reset-author`, `git push --force-with-lease` (uniquement sur ma branche, avant relecture). 2) `git status` avant `git add`, fichier supprimé. 3) Ordre de vérification : qui es-tu ? (401) → as-tu le droit ? (403) → ça existe ? (404). 4) Les comptes ne sont créés qu'au 1er démarrage (`DonneesInitiales`) : il faut vider le volume `auth-data` (à faire) |
| 2 | 11/12 et 16/12 | A (BrightNight725) | Création des comptes de test au démarrage : 1 admin et 2 clubs (T4) ; PR #7 d'auth-service fusionnée dans `develop` | *(À compléter par A)* | *(À compléter par A)* |
| 2 | 17/12 | B (Kilyan Hoarau) | Avec l'aide d'un assistant IA (Claude) : correction de la lecture du jeton JWT dans mes 2 services + 3 tests JUnit par service (PR #8) ; README, documentation de l'API et collection Bruno adaptés au projet réel | Mes services refusaient tous les jetons d'auth-service (401) | La clé `JWT_SECRET` était lue telle quelle chez moi et décodée en Base64 chez A : même décodage des deux côtés, et identifiant lu dans `email` au lieu de `login` |
| 3 | | A | | | |
| 3 | | B | | | |

Exemple de ligne bien remplie :

| 2 | 11/12 | B | Route POST /api/reservations + règle RG1 (requête de chevauchement) | Deux créneaux qui se touchent (9h-12h / 12h-14h) étaient refusés | Condition `debut < fin_existante ET fin > debut_existante` (strictement), test JUnit ajouté |
