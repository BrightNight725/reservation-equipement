<?php
/** F1 : page de connexion. */
declare(strict_types=1);
require __DIR__ . '/../inc/bootstrap.php';
require __DIR__ . '/../inc/layout.php';

if (estConnecte()) {
    rediriger('/index.php');
}

$erreur = null;
$email = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    verifierCsrf();
    $email = champ($_POST, 'email');
    $motDePasse = champ($_POST, 'motDePasse');

    $reponse = api('POST', '/api/auth/login', ['email' => $email, 'password' => $motDePasse]);

    if ($reponse['statut'] === 200) {
        // Nouvel identifiant de session après connexion (empêche la "fixation de session")
        session_regenerate_id(true);
        $_SESSION['jeton'] = $reponse['donnees']['token'];
        $_SESSION['utilisateur'] = utilisateurDuJeton($_SESSION['jeton']);
        rediriger('/index.php');
    }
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
