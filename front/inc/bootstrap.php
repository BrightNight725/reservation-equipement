<?php
/**
 * Fichier inclus au début de CHAQUE page (require __DIR__ . '/../inc/bootstrap.php').
 * Il démarre la session et fournit les petites fonctions utilisées partout.
 *
 * Ce dossier inc/ est EN DEHORS du dossier public : on ne peut pas l'ouvrir depuis le navigateur.
 */

declare(strict_types=1);

// Adresse de la gateway, par son NOM de service Docker (T5). Le front n'appelle QUE la gateway.
const API_URL = 'http://gateway';

// ---------------------------------------------------------------------------
// Session sécurisée : c'est ici qu'on garde le jeton JWT, CÔTÉ SERVEUR.
// Le navigateur ne reçoit qu'un identifiant de session dans un cookie :
//   HttpOnly  -> un script ne peut pas le lire (protège du vol par XSS)
//   SameSite  -> le cookie n'est pas envoyé depuis un autre site (protège du CSRF)
//   Secure    -> envoyé seulement en HTTPS (si on passe par le port 443)
// ---------------------------------------------------------------------------
$enHttps = ($_SERVER['HTTP_X_FORWARDED_PROTO'] ?? '') === 'https';
session_set_cookie_params([
    'lifetime' => 0,
    'path'     => '/',
    'httponly' => true,
    'samesite' => 'Strict',
    'secure'   => $enHttps,
]);
session_name('REUNISPORT');
session_start();

/**
 * e() = "échapper" : transforme < > " ' & en entités HTML (&lt; &gt; ...).
 * À utiliser pour TOUT ce qu'on affiche et qui vient des données (S6).
 * Ex : un club nommé <script>alert(1)</script> s'affichera comme du texte, sans s'exécuter.
 */
function e(mixed $valeur): string
{
    return htmlspecialchars((string) $valeur, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

/** Redirige vers une autre page de NOTRE site et arrête le script. */
function rediriger(string $page): never
{
    header('Location: ' . $page);
    exit;
}

/** Message affiché une seule fois sur la page suivante ("Réservation enregistrée"...). */
function flash(string $type, string $message): void
{
    $_SESSION['flash'] = ['type' => $type, 'message' => $message];
}

function lireFlash(): ?array
{
    $f = $_SESSION['flash'] ?? null;
    unset($_SESSION['flash']);
    return $f;
}

// ---------------------------------------------------------------------------
// Utilisateur connecté
// ---------------------------------------------------------------------------
function utilisateur(): ?array
{
    return $_SESSION['utilisateur'] ?? null;
}

// Connecté = on a un badge ET un utilisateur dans la session
function estConnecte(): bool
{
    return isset($_SESSION['jeton'], $_SESSION['utilisateur']);
}

function role(): ?string
{
    return utilisateur()['role'] ?? null;
}

/**
 * Lit l'e-mail, le rôle et le club écrits au milieu du jeton JWT, pour l'affichage.
 * On ne vérifie pas la signature ici : le jeton vient directement de auth-service, et les
 * services Java la vérifient à chaque appel (c'est là que se fait la vraie sécurité).
 */
function utilisateurDuJeton(string $jeton): array
{
    $milieu = explode('.', $jeton)[1] ?? '';
    // Le JWT utilise "-" et "_" à la place de "+" et "/" du Base64 classique
    $contenu = json_decode((string) base64_decode(strtr($milieu, '-_', '+/')), true) ?? [];
    return [
        'email' => $contenu['email'] ?? '',
        'role'  => $contenu['role'] ?? '',
        'club'  => $contenu['club'] ?? null,
    ];
}

/** Nom affiché en haut de page : le club, sinon l'e-mail si le club n'est pas dans le jeton. */
function nomAffiche(): string
{
    $u = utilisateur();
    return $u['club'] ?? (role() === 'ADMIN' ? 'Administrateur' : ($u['email'] ?? ''));
}

/** À appeler en haut d'une page réservée : renvoie vers la connexion ou affiche "accès refusé". */
function exigerRole(string ...$roles): void
{
    if (!estConnecte()) {
        flash('info', 'Connectez-vous pour accéder à cette page.');
        rediriger('/connexion.php');
    }
    if (!in_array(role(), $roles, true)) {
        http_response_code(403);
        exit('Accès refusé');
    }
}

// ---------------------------------------------------------------------------
// Protection CSRF : chaque formulaire POST contient un jeton secret aléatoire.
// Un site pirate ne peut pas le connaître, donc ne peut pas faire soumettre
// un formulaire à notre place (ex : annuler une réservation).
// ---------------------------------------------------------------------------
function jetonCsrf(): string
{
    // random_bytes : 32 octets impossibles à deviner, créés une seule fois par session
    if (empty($_SESSION['csrf'])) {
        $_SESSION['csrf'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrf'];
}

function champCsrf(): string
{
    return '<input type="hidden" name="csrf" value="' . e(jetonCsrf()) . '">';
}

function verifierCsrf(): void
{
    $recu = $_POST['csrf'] ?? '';
    // hash_equals compare sans révéler, par le temps de réponse, combien de caractères sont bons
    if (!is_string($recu) || !hash_equals(jetonCsrf(), $recu)) {
        http_response_code(400);
        exit('Formulaire expiré, rechargez la page.');
    }
}

// ---------------------------------------------------------------------------
// Appel de l'API (via la gateway) avec cURL, côté serveur.
// Renvoie ['statut' => code HTTP, 'donnees' => tableau PHP décodé du JSON]
// ---------------------------------------------------------------------------
function api(string $methode, string $chemin, ?array $corps = null): array
{
    $entetes = [
        'Accept: application/json',
        // On transmet l'IP du visiteur pour le journal des connexions (S7)
        'X-Real-IP: ' . ($_SERVER['HTTP_X_REAL_IP'] ?? $_SERVER['REMOTE_ADDR'] ?? ''),
    ];
    if (!empty($_SESSION['jeton'])) {
        // On montre le badge JWT à l'API
        $entetes[] = 'Authorization: Bearer ' . $_SESSION['jeton'];
    }

    // cURL = l'outil de PHP pour envoyer une requête HTTP à un autre serveur
    $ch = curl_init(API_URL . $chemin);
    curl_setopt($ch, CURLOPT_CUSTOMREQUEST, $methode);
    curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
    // On attend 8 secondes au maximum
    curl_setopt($ch, CURLOPT_TIMEOUT, 8);
    if ($corps !== null) {
        $entetes[] = 'Content-Type: application/json';
        // json_encode : tableau PHP -> texte JSON
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($corps));
    }
    curl_setopt($ch, CURLOPT_HTTPHEADER, $entetes);

    $reponse = curl_exec($ch);
    $statut = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    curl_close($ch);

    if ($reponse === false) {
        return ['statut' => 503, 'donnees' => ['erreur' => 'Service indisponible, réessayez plus tard.']];
    }

    // Jeton expiré (1 h) : on déconnecte proprement
    if ($statut === 401 && !empty($_SESSION['jeton'])) {
        $_SESSION = [];
        session_regenerate_id(true);
        flash('info', 'Votre session a expiré, reconnectez-vous.');
        rediriger('/connexion.php');
    }

    // json_decode : texte JSON -> tableau PHP
    $donnees = json_decode((string) $reponse, true);
    if (!is_array($donnees)) {
        // Ex : la gateway renvoie une page d'erreur 502 si un service est arrêté
        $donnees = $statut >= 400 ? ['erreur' => 'Service indisponible (' . $statut . ').'] : [];
    }
    return ['statut' => $statut, 'donnees' => $donnees];
}

/** Message d'erreur lisible à partir d'une réponse de l'API. */
function messageErreur(array $reponse): string
{
    if ($reponse['statut'] === 429) {
        // La gateway limite le nombre de connexions par minute (anti force brute)
        return 'Trop de tentatives de connexion, patientez une minute.';
    }
    // auth-service écrit "error", les deux autres services écrivent "erreur"
    return (string) ($reponse['donnees']['erreur']
        ?? $reponse['donnees']['error']
        ?? 'Erreur inattendue (' . $reponse['statut'] . ').');
}

// ---------------------------------------------------------------------------
// Petites aides d'affichage
// ---------------------------------------------------------------------------
const MOIS = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août',
              'septembre', 'octobre', 'novembre', 'décembre'];
const JOURS = ['lundi', 'mardi', 'mercredi', 'jeudi', 'vendredi', 'samedi', 'dimanche'];

/** "2026-12-13" -> "samedi 13 décembre 2026" */
function dateFr(string $iso): string
{
    $d = DateTimeImmutable::createFromFormat('!Y-m-d', $iso);
    if ($d === false) {
        return $iso;
    }
    return JOURS[(int) $d->format('N') - 1] . ' ' . $d->format('j') . ' ' . MOIS[(int) $d->format('n') - 1] . ' ' . $d->format('Y');
}

/** "09:00:00" -> "9 h" ; "09:30:00" -> "9 h 30" */
function heureFr(string $heure): string
{
    [$h, $m] = array_map('intval', explode(':', $heure));
    return $h . ' h' . ($m > 0 ? ' ' . str_pad((string) $m, 2, '0', STR_PAD_LEFT) : '');
}

const TYPES = ['SALLE' => 'Salle', 'TERRAIN' => 'Terrain', 'MATERIEL' => 'Matériel', 'TRANSPORT' => 'Transport'];

function libelleType(string $type): string
{
    return TYPES[$type] ?? $type;
}

function capaciteFr(array $equipement): string
{
    $unite = $equipement['type'] === 'MATERIEL' ? 'unités' : 'personnes';
    return (int) $equipement['capacite'] . ' ' . $unite;
}

/** Lit un champ texte d'un formulaire, sans planter si c'est un tableau (?x[]=...) */
function champ(array $source, string $nom): string
{
    $v = $source[$nom] ?? '';
    return is_string($v) ? trim($v) : '';
}

// Heure de La Réunion pour toutes les dates du site
date_default_timezone_set('Indian/Reunion');
