<?php
/** F1 : page de connexion. */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

// Déjà connecté : inutile de revenir sur cette page
if (estConnecte()) {
    rediriger('/index.php');
}

$erreur = null;
$email = '';

// GET = on ouvre la page ; POST = on a cliqué sur "Se connecter"
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verifierCsrf();
    // 1) On lit ce que la personne a tapé
    $email = champ($_POST, 'email');
    $motDePasse = champ($_POST, 'motDePasse');

    // 2) On demande à auth-service si c'est bon : la page ne vérifie pas le mot de passe elle-même
    $reponse = api('POST', '/api/auth/login', ['email' => $email, 'password' => $motDePasse]);

    // 3) 200 = accepté
    if ($reponse['statut'] === 200) {
        // Nouvel identifiant de session après connexion (empêche la "fixation de session")
        session_regenerate_id(true);
        // Le badge reste ici, sur le serveur : le navigateur n'a qu'un cookie avec un numéro de session
        $_SESSION['jeton'] = $reponse['donnees']['token'];
        $_SESSION['utilisateur'] = utilisateurDuJeton($_SESSION['jeton']);
        rediriger('/index.php');
    }
    // 4) Sinon (401, 429...) : on prépare le message d'erreur
    $erreur = messageErreur($reponse);
}

entete('Connexion', 'connexion');
?>
<div class="carte formulaire-etroit">
    <p class="surtitre">Espace des clubs</p>
    <h1>Connexion</h1>
    <p class="doux">Réservé aux responsables de club et à la ligue.</p>

    <?php if ($erreur !== null): ?>
        <p class="alerte alerte-erreur mt-16" role="alert"><?= e($erreur) ?></p>
    <?php endif; ?>

    <form method="post" action="/connexion.php" class="mt-20">
        <?= champCsrf() ?>
        <div class="mb-16">
            <label for="email">Adresse e-mail</label>
            <input id="email" name="email" type="email" value="<?= e($email) ?>" required maxlength="255" autocomplete="username">
        </div>
        <div class="mb-20">
            <label for="motDePasse">Mot de passe</label>
            <input id="motDePasse" name="motDePasse" type="password" required maxlength="128" autocomplete="current-password">
        </div>
        <button type="submit" class="bouton">Se connecter</button>
    </form>
</div>
<?php pied();
